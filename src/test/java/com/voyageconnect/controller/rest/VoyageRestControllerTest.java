package com.voyageconnect.controller.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.voyageconnect.dto.*;
import com.voyageconnect.entity.Voyage;
import com.voyageconnect.service.VoyageService;
import com.voyageconnect.exception.ResourceNotFoundException;
import com.voyageconnect.exception.BusinessRuleException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests unitaires pour VoyageRestController.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@WebMvcTest(VoyageRestController.class)
class VoyageRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VoyageService voyageService;

    @Autowired
    private ObjectMapper objectMapper;

    private Voyage testVoyage;
    private VoyageDto testVoyageDto;
    private VoyageCreateDto testVoyageCreateDto;
    private VoyageUpdateDto testVoyageUpdateDto;

    @BeforeEach
    void setUp() {
        // Créer un voyage de test
        testVoyage = new Voyage();
        testVoyage.setId(1L);
        testVoyage.setTitle("Voyage à Paris");
        testVoyage.setDescription("Découvrez la ville lumière");
        testVoyage.setPrice(new BigDecimal("999.99"));
        testVoyage.setStartDate(LocalDateTime.now().plusDays(30));
        testVoyage.setEndDate(LocalDateTime.now().plusDays(37));
        testVoyage.setDurationDays(7);
        testVoyage.setDifficultyLevel("Moyen");
        testVoyage.setMaxParticipants(20);
        testVoyage.setCurrentParticipants(5);
        testVoyage.setIsActive(true);
        testVoyage.setIsFeatured(false);
        testVoyage.setRating(4.5);
        testVoyage.setReviewCount(10);

        // Créer un DTO de test
        testVoyageDto = new VoyageDto();
        testVoyageDto.setId(1L);
        testVoyageDto.setTitle("Voyage à Paris");
        testVoyageDto.setDescription("Découvrez la ville lumière");
        testVoyageDto.setPrice(new BigDecimal("999.99"));
        testVoyageDto.setDurationDays(7);
        testVoyageDto.setDifficultyLevel("Moyen");
        testVoyageDto.setMaxParticipants(20);
        testVoyageDto.setCurrentParticipants(5);
        testVoyageDto.setIsActive(true);
        testVoyageDto.setIsFeatured(false);
        testVoyageDto.setRating(4.5);
        testVoyageDto.setReviewCount(10);

        // Créer un DTO de création
        testVoyageCreateDto = new VoyageCreateDto();
        testVoyageCreateDto.setTitle("Nouveau Voyage");
        testVoyageCreateDto.setDescription("Description du nouveau voyage");
        testVoyageCreateDto.setPrice(new BigDecimal("1299.99"));
        testVoyageCreateDto.setStartDate(LocalDateTime.now().plusDays(60));
        testVoyageCreateDto.setEndDate(LocalDateTime.now().plusDays(67));
        testVoyageCreateDto.setDurationDays(7);
        testVoyageCreateDto.setDifficultyLevel("Facile");
        testVoyageCreateDto.setMaxParticipants(15);
        testVoyageCreateDto.setDestinationId(1L);

        // Créer un DTO de mise à jour
        testVoyageUpdateDto = new VoyageUpdateDto();
        testVoyageUpdateDto.setTitle("Voyage Mis à Jour");
        testVoyageUpdateDto.setDescription("Nouvelle description");
        testVoyageUpdateDto.setPrice(new BigDecimal("1499.99"));
    }

    @Test
    void getAllVoyages_ShouldReturnPageOfVoyages() throws Exception {
        // Given
        Page<Voyage> voyagePage = new PageImpl<>(Arrays.asList(testVoyage), PageRequest.of(0, 10), 1);
        when(voyageService.findAllVoyages(any(PageRequest.class))).thenReturn(voyagePage);

        // When & Then
        mockMvc.perform(get("/api/v1/voyages")
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Voyage à Paris"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getVoyageById_ShouldReturnVoyage_WhenVoyageExists() throws Exception {
        // Given
        when(voyageService.findVoyageById(1L)).thenReturn(Optional.of(testVoyage));

        // When & Then
        mockMvc.perform(get("/api/v1/voyages/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Voyage à Paris"))
                .andExpect(jsonPath("$.price").value(999.99));
    }

    @Test
    void getVoyageById_ShouldReturnNotFound_WhenVoyageDoesNotExist() throws Exception {
        // Given
        when(voyageService.findVoyageById(999L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/v1/voyages/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createVoyage_ShouldReturnCreatedVoyage_WhenValidVoyage() throws Exception {
        // Given
        when(voyageService.createVoyage(any(Voyage.class))).thenReturn(testVoyage);

        // When & Then
        mockMvc.perform(post("/api/v1/voyages")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testVoyageCreateDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Voyage à Paris"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createVoyage_ShouldReturnBadRequest_WhenInvalidVoyage() throws Exception {
        // Given
        VoyageCreateDto invalidDto = new VoyageCreateDto();
        invalidDto.setTitle(""); // Titre vide

        // When & Then
        mockMvc.perform(post("/api/v1/voyages")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createVoyage_ShouldReturnForbidden_WhenUserNotAdmin() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/voyages")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testVoyageCreateDto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateVoyage_ShouldReturnUpdatedVoyage_WhenValidUpdate() throws Exception {
        // Given
        when(voyageService.updateVoyage(eq(1L), any(Voyage.class))).thenReturn(testVoyage);

        // When & Then
        mockMvc.perform(put("/api/v1/voyages/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testVoyageUpdateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateVoyage_ShouldReturnNotFound_WhenVoyageDoesNotExist() throws Exception {
        // Given
        when(voyageService.updateVoyage(eq(999L), any(Voyage.class)))
                .thenThrow(new ResourceNotFoundException("Voyage", 999L));

        // When & Then
        mockMvc.perform(put("/api/v1/voyages/999")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testVoyageUpdateDto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateVoyage_ShouldReturnForbidden_WhenUserNotAdmin() throws Exception {
        // When & Then
        mockMvc.perform(put("/api/v1/voyages/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testVoyageUpdateDto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteVoyage_ShouldReturnNoContent_WhenVoyageExists() throws Exception {
        // Given
        doNothing().when(voyageService).deleteVoyage(1L);

        // When & Then
        mockMvc.perform(delete("/api/v1/voyages/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteVoyage_ShouldReturnNotFound_WhenVoyageDoesNotExist() throws Exception {
        // Given
        doThrow(new ResourceNotFoundException("Voyage", 999L))
                .when(voyageService).deleteVoyage(999L);

        // When & Then
        mockMvc.perform(delete("/api/v1/voyages/999")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteVoyage_ShouldReturnForbidden_WhenUserNotAdmin() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/v1/voyages/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void getActiveVoyages_ShouldReturnActiveVoyages() throws Exception {
        // Given
        Page<Voyage> voyagePage = new PageImpl<>(Arrays.asList(testVoyage), PageRequest.of(0, 10), 1);
        when(voyageService.findActiveVoyages(any(PageRequest.class))).thenReturn(voyagePage);

        // When & Then
        mockMvc.perform(get("/api/v1/voyages/active")
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].isActive").value(true));
    }

    @Test
    void getFeaturedVoyages_ShouldReturnFeaturedVoyages() throws Exception {
        // Given
        testVoyage.setIsFeatured(true);
        Page<Voyage> voyagePage = new PageImpl<>(Arrays.asList(testVoyage), PageRequest.of(0, 10), 1);
        when(voyageService.findFeaturedVoyages(any(PageRequest.class))).thenReturn(voyagePage);

        // When & Then
        mockMvc.perform(get("/api/v1/voyages/featured")
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].isFeatured").value(true));
    }

    @Test
    void getVoyagesByDestination_ShouldReturnVoyagesForDestination() throws Exception {
        // Given
        Page<Voyage> voyagePage = new PageImpl<>(Arrays.asList(testVoyage), PageRequest.of(0, 10), 1);
        when(voyageService.findVoyagesByDestination(eq(1L), any(PageRequest.class))).thenReturn(voyagePage);

        // When & Then
        mockMvc.perform(get("/api/v1/voyages/destination/1")
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1));
    }

    @Test
    void searchVoyages_ShouldReturnMatchingVoyages() throws Exception {
        // Given
        Page<Voyage> voyagePage = new PageImpl<>(Arrays.asList(testVoyage), PageRequest.of(0, 10), 1);
        when(voyageService.searchVoyages(eq("Paris"), any(PageRequest.class))).thenReturn(voyagePage);

        // When & Then
        mockMvc.perform(get("/api/v1/voyages/search")
                .param("q", "Paris")
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1));
    }

    @Test
    void checkAvailability_ShouldReturnTrue_WhenAvailable() throws Exception {
        // Given
        when(voyageService.checkAvailability(1L, 5)).thenReturn(true);

        // When & Then
        mockMvc.perform(get("/api/v1/voyages/1/availability")
                .param("participants", "5")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void checkAvailability_ShouldReturnFalse_WhenNotAvailable() throws Exception {
        // Given
        when(voyageService.checkAvailability(1L, 25)).thenReturn(false);

        // When & Then
        mockMvc.perform(get("/api/v1/voyages/1/availability")
                .param("participants", "25")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));
    }

    @Test
    void calculatePrice_ShouldReturnPrice_WhenValidRequest() throws Exception {
        // Given
        when(voyageService.calculatePrice(1L, 2, Arrays.asList(1L, 2L)))
                .thenReturn(new BigDecimal("1999.98"));

        // When & Then
        mockMvc.perform(get("/api/v1/voyages/1/price")
                .param("participants", "2")
                .param("options", "1,2")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(1999.98));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void activateVoyage_ShouldReturnActivatedVoyage_WhenValidRequest() throws Exception {
        // Given
        testVoyage.setIsActive(true);
        when(voyageService.activateVoyage(1L, true)).thenReturn(testVoyage);

        // When & Then
        mockMvc.perform(patch("/api/v1/voyages/1/activate")
                .with(csrf())
                .param("active", "true")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void setVoyageFeatured_ShouldReturnUpdatedVoyage_WhenValidRequest() throws Exception {
        // Given
        testVoyage.setIsFeatured(true);
        when(voyageService.setVoyageFeatured(1L, true)).thenReturn(testVoyage);

        // When & Then
        mockMvc.perform(patch("/api/v1/voyages/1/featured")
                .with(csrf())
                .param("featured", "true")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isFeatured").value(true));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void addHotelToVoyage_ShouldReturnUpdatedVoyage_WhenValidRequest() throws Exception {
        // Given
        when(voyageService.addHotelToVoyage(1L, 2L)).thenReturn(testVoyage);

        // When & Then
        mockMvc.perform(post("/api/v1/voyages/1/hotels")
                .with(csrf())
                .param("hotelId", "2")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void removeHotelFromVoyage_ShouldReturnUpdatedVoyage_WhenValidRequest() throws Exception {
        // Given
        when(voyageService.removeHotelFromVoyage(1L, 1L)).thenReturn(testVoyage);

        // When & Then
        mockMvc.perform(delete("/api/v1/voyages/1/hotels/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void addFlightToVoyage_ShouldReturnUpdatedVoyage_WhenValidRequest() throws Exception {
        // Given
        when(voyageService.addFlightToVoyage(1L, 2L)).thenReturn(testVoyage);

        // When & Then
        mockMvc.perform(post("/api/v1/voyages/1/flights")
                .with(csrf())
                .param("flightId", "2")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void removeFlightFromVoyage_ShouldReturnUpdatedVoyage_WhenValidRequest() throws Exception {
        // Given
        when(voyageService.removeFlightFromVoyage(1L, 1L)).thenReturn(testVoyage);

        // When & Then
        mockMvc.perform(delete("/api/v1/voyages/1/flights/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getVoyageStats_ShouldReturnStatistics() throws Exception {
        // Given
        when(voyageService.countActiveVoyages()).thenReturn(10L);
        when(voyageService.countFeaturedVoyages()).thenReturn(3L);
        when(voyageService.countTotalVoyages()).thenReturn(25L);

        // When & Then
        mockMvc.perform(get("/api/v1/voyages/stats")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVoyages").value(25))
                .andExpect(jsonPath("$.activeVoyages").value(10))
                .andExpect(jsonPath("$.featuredVoyages").value(3));
    }
}
