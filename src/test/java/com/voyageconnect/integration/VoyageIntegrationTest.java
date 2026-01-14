package com.voyageconnect.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voyageconnect.entity.*;
import com.voyageconnect.repository.*;
import com.voyageconnect.service.UserService;
import com.voyageconnect.service.RoleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration pour les fonctionnalités de voyage.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
class VoyageIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private VoyageRepository voyageRepository;

    @Autowired
    private DestinationRepository destinationRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    private Destination testDestination;
    private Hotel testHotel;
    private Flight testFlight;
    private User testUser;
    private Role clientRole;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();

        // Créer les rôles
        clientRole = roleRepository.findByName("CLIENT")
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName("CLIENT");
                    role.setDescription("Client role");
                    role.setIsActive(true);
                    return roleRepository.save(role);
                });

        // Créer un utilisateur de test
        testUser = new User();
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("$2a$12$encodedPassword");
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setPhoneNumber("+33612345678");
        testUser.setIsActive(true);
        testUser.setEmailVerified(true);
        testUser.setRoles(Set.of(clientRole));
        testUser = userRepository.save(testUser);

        // Créer une destination de test
        testDestination = new Destination();
        testDestination.setCity("Paris");
        testDestination.setCountry("France");
        testDestination.setDescription("La ville lumière");
        testDestination.setIsActive(true);
        testDestination = destinationRepository.save(testDestination);

        // Créer un hôtel de test
        testHotel = new Hotel();
        testHotel.setName("Hotel Test");
        testHotel.setAddress("123 Test Street");
        testHotel.setCity("Paris");
        testHotel.setCountry("France");
        testHotel.setStars(4);
        testHotel.setIsActive(true);
        testHotel = hotelRepository.save(testHotel);

        // Créer un vol de test
        testFlight = new Flight();
        testFlight.setFlightNumber("AF123");
        testFlight.setAirline("Air France");
        testFlight.setDepartureCity("New York");
        testFlight.setArrivalCity("Paris");
        testFlight.setDepartureTime(LocalDateTime.now().plusDays(30));
        testFlight.setArrivalTime(LocalDateTime.now().plusDays(31));
        testFlight.setIsActive(true);
        testFlight = flightRepository.save(testFlight);
    }

    @Test
    void createAndRetrieveVoyage_ShouldWorkEndToEnd() throws Exception {
        // Créer un voyage
        Map<String, Object> voyageData = new HashMap<>();
        voyageData.put("title", "Voyage à Paris");
        voyageData.put("description", "Découvrez la ville lumière");
        voyageData.put("price", new BigDecimal("999.99"));
        voyageData.put("startDate", LocalDateTime.now().plusDays(60));
        voyageData.put("endDate", LocalDateTime.now().plusDays(67));
        voyageData.put("durationDays", 7);
        voyageData.put("difficultyLevel", "Moyen");
        voyageData.put("maxParticipants", 20);
        voyageData.put("isActive", true);
        voyageData.put("isFeatured", false);
        voyageData.put("destinationId", testDestination.getId());
        voyageData.put("hotelIds", Arrays.asList(testHotel.getId()));
        voyageData.put("flightIds", Arrays.asList(testFlight.getId()));

        String voyageJson = objectMapper.writeValueAsString(voyageData);

        // Créer le voyage avec un utilisateur admin
        mockMvc.perform(post("/api/v1/voyages")
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin")
                        .roles("ADMIN"))
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(voyageJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Voyage à Paris"))
                .andExpect(jsonPath("$.price").value(999.99))
                .andExpect(jsonPath("$.destination.city").value("Paris"));

        // Vérifier que le voyage a été créé en base
        List<Voyage> voyages = voyageRepository.findAll();
        assertEquals(1, voyages.size());
        Voyage createdVoyage = voyages.get(0);
        assertEquals("Voyage à Paris", createdVoyage.getTitle());
        assertEquals(new BigDecimal("999.99"), createdVoyage.getPrice());
        assertEquals(testDestination.getId(), createdVoyage.getDestination().getId());

        // Récupérer le voyage via l'API
        mockMvc.perform(get("/api/v1/voyages/" + createdVoyage.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdVoyage.getId()))
                .andExpect(jsonPath("$.title").value("Voyage à Paris"))
                .andExpect(jsonPath("$.price").value(999.99));
    }

    @Test
    void searchVoyages_ShouldReturnMatchingResults() throws Exception {
        // Créer plusieurs voyages
        createTestVoyage("Voyage à Paris", "Découvrez Paris", testDestination);
        createTestVoyage("Voyage à Rome", "Découvrez Rome", testDestination);
        createTestVoyage("Voyage à Londres", "Découvrez Londres", testDestination);

        // Rechercher les voyages contenant "Paris"
        mockMvc.perform(get("/api/v1/voyages/search")
                .param("q", "Paris")
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title", containsString("Paris")));

        // Rechercher tous les voyages
        mockMvc.perform(get("/api/v1/voyages")
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content", hasSize(3)))
                .andExpect(jsonPath("$.totalElements").value(3));
    }

    @Test
    void updateVoyage_ShouldModifyExistingVoyage() throws Exception {
        // Créer un voyage
        Voyage voyage = createTestVoyage("Voyage Original", "Description originale", testDestination);

        // Préparer les données de mise à jour
        Map<String, Object> updateData = new HashMap<>();
        updateData.put("title", "Voyage Modifié");
        updateData.put("description", "Description modifiée");
        updateData.put("price", new BigDecimal("1499.99"));
        updateData.put("version", voyage.getVersion());

        String updateJson = objectMapper.writeValueAsString(updateData);

        // Mettre à jour le voyage
        mockMvc.perform(put("/api/v1/voyages/" + voyage.getId())
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin")
                        .roles("ADMIN"))
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Voyage Modifié"))
                .andExpect(jsonPath("$.description").value("Description modifiée"))
                .andExpect(jsonPath("$.price").value(1499.99));

        // Vérifier en base
        Voyage updatedVoyage = voyageRepository.findById(voyage.getId()).orElse(null);
        assertNotNull(updatedVoyage);
        assertEquals("Voyage Modifié", updatedVoyage.getTitle());
        assertEquals("Description modifiée", updatedVoyage.getDescription());
        assertEquals(new BigDecimal("1499.99"), updatedVoyage.getPrice());
    }

    @Test
    void deleteVoyage_ShouldRemoveVoyage() throws Exception {
        // Créer un voyage
        Voyage voyage = createTestVoyage("Voyage à Supprimer", "Description", testDestination);

        // Supprimer le voyage
        mockMvc.perform(delete("/api/v1/voyages/" + voyage.getId())
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin")
                        .roles("ADMIN"))
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        // Vérifier que le voyage a été supprimé
        Optional<Voyage> deletedVoyage = voyageRepository.findById(voyage.getId());
        assertFalse(deletedVoyage.isPresent());
    }

    @Test
    void checkAvailability_ShouldReturnCorrectStatus() throws Exception {
        // Créer un voyage avec 20 places max
        Voyage voyage = createTestVoyage("Voyage Test", "Description", testDestination);
        voyage.setMaxParticipants(20);
        voyage.setCurrentParticipants(5);
        voyage = voyageRepository.save(voyage);

        // Vérifier la disponibilité pour 10 participants (devrait être disponible)
        mockMvc.perform(get("/api/v1/voyages/" + voyage.getId() + "/availability")
                .param("participants", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));

        // Vérifier la disponibilité pour 20 participants (devrait être disponible)
        mockMvc.perform(get("/api/v1/voyages/" + voyage.getId() + "/availability")
                .param("participants", "15")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));

        // Vérifier la disponibilité pour 25 participants (devrait être indisponible)
        mockMvc.perform(get("/api/v1/voyages/" + voyage.getId() + "/availability")
                .param("participants", "25")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));
    }

    @Test
    void calculatePrice_ShouldReturnCorrectPrice() throws Exception {
        // Créer un voyage
        Voyage voyage = createTestVoyage("Voyage Test", "Description", testDestination);
        voyage.setPrice(new BigDecimal("999.99"));
        voyage = voyageRepository.save(voyage);

        // Calculer le prix pour 2 participants
        mockMvc.perform(get("/api/v1/voyages/" + voyage.getId() + "/price")
                .param("participants", "2")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(1999.98)); // 999.99 * 2
    }

    @Test
    void addAndRemoveHotelFromVoyage_ShouldWorkCorrectly() throws Exception {
        // Créer un voyage sans hôtel
        Voyage voyage = createTestVoyage("Voyage Test", "Description", testDestination);
        voyage.setHotels(new ArrayList<>());
        voyage = voyageRepository.save(voyage);

        // Ajouter un hôtel
        mockMvc.perform(post("/api/v1/voyages/" + voyage.getId() + "/hotels")
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin")
                        .roles("ADMIN"))
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .param("hotelId", testHotel.getId().toString())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hotels", hasSize(1)));

        // Vérifier en base
        Voyage voyageWithHotel = voyageRepository.findById(voyage.getId()).orElse(null);
        assertNotNull(voyageWithHotel);
        assertEquals(1, voyageWithHotel.getHotels().size());

        // Supprimer l'hôtel
        mockMvc.perform(delete("/api/v1/voyages/" + voyage.getId() + "/hotels/" + testHotel.getId())
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin")
                        .roles("ADMIN"))
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hotels", hasSize(0)));

        // Vérifier en base
        Voyage voyageWithoutHotel = voyageRepository.findById(voyage.getId()).orElse(null);
        assertNotNull(voyageWithoutHotel);
        assertEquals(0, voyageWithoutHotel.getHotels().size());
    }

    @Test
    void unauthorizedAccess_ShouldReturnForbidden() throws Exception {
        // Tenter de créer un voyage sans être admin
        Map<String, Object> voyageData = new HashMap<>();
        voyageData.put("title", "Voyage Non Autorisé");
        voyageData.put("description", "Description");
        voyageData.put("price", new BigDecimal("999.99"));
        voyageData.put("destinationId", testDestination.getId());

        String voyageJson = objectMapper.writeValueAsString(voyageData);

        mockMvc.perform(post("/api/v1/voyages")
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("testuser")
                        .roles("CLIENT"))
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(voyageJson))
                .andExpect(status().isForbidden());

        // Tenter de supprimer un voyage sans être admin
        Voyage voyage = createTestVoyage("Voyage Test", "Description", testDestination);

        mockMvc.perform(delete("/api/v1/voyages/" + voyage.getId())
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("testuser")
                        .roles("CLIENT"))
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void validationErrors_ShouldReturnBadRequest() throws Exception {
        // Créer un voyage avec des données invalides
        Map<String, Object> invalidVoyageData = new HashMap<>();
        invalidVoyageData.put("title", ""); // Titre vide
        invalidVoyageData.put("description", "Description");
        invalidVoyageData.put("price", new BigDecimal("-100")); // Prix négatif
        invalidVoyageData.put("destinationId", testDestination.getId());

        String voyageJson = objectMapper.writeValueAsString(invalidVoyageData);

        mockMvc.perform(post("/api/v1/voyages")
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin")
                        .roles("ADMIN"))
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(voyageJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").exists());
    }

    /**
     * Méthode utilitaire pour créer un voyage de test.
     */
    private Voyage createTestVoyage(String title, String description, Destination destination) {
        Voyage voyage = new Voyage();
        voyage.setTitle(title);
        voyage.setDescription(description);
        voyage.setPrice(new BigDecimal("999.99"));
        voyage.setStartDate(LocalDateTime.now().plusDays(30));
        voyage.setEndDate(LocalDateTime.now().plusDays(37));
        voyage.setDurationDays(7);
        voyage.setDifficultyLevel("Moyen");
        voyage.setMaxParticipants(20);
        voyage.setCurrentParticipants(0);
        voyage.setIsActive(true);
        voyage.setIsFeatured(false);
        voyage.setRating(0.0);
        voyage.setReviewCount(0);
        voyage.setDestination(destination);
        voyage.setCreatedAt(LocalDateTime.now());
        voyage.setUpdatedAt(LocalDateTime.now());
        return voyageRepository.save(voyage);
    }
}
