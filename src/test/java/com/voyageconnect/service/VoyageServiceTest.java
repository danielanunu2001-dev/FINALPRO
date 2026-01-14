package com.voyageconnect.service;

import com.voyageconnect.entity.*;
import com.voyageconnect.exception.*;
import com.voyageconnect.repository.VoyageRepository;
import com.voyageconnect.repository.DestinationRepository;
import com.voyageconnect.repository.HotelRepository;
import com.voyageconnect.repository.FlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour VoyageService.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class VoyageServiceTest {

    @Mock
    private VoyageRepository voyageRepository;

    @Mock
    private DestinationRepository destinationRepository;

    @Mock
    private HotelRepository hotelRepository;

    @Mock
    private FlightRepository flightRepository;

    @InjectMocks
    private VoyageServiceImpl voyageService;

    private Voyage testVoyage;
    private Destination testDestination;
    private Hotel testHotel;
    private Flight testFlight;

    @BeforeEach
    void setUp() {
        // Créer une destination de test
        testDestination = new Destination();
        testDestination.setId(1L);
        testDestination.setCity("Paris");
        testDestination.setCountry("France");
        testDestination.setIsActive(true);

        // Créer un hôtel de test
        testHotel = new Hotel();
        testHotel.setId(1L);
        testHotel.setName("Hotel Test");
        testHotel.setIsActive(true);

        // Créer un vol de test
        testFlight = new Flight();
        testFlight.setId(1L);
        testFlight.setFlightNumber("AF123");
        testFlight.setIsActive(true);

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
        testVoyage.setDestination(testDestination);
        testVoyage.setHotels(Arrays.asList(testHotel));
        testVoyage.setFlights(Arrays.asList(testFlight));
        testVoyage.setCreatedAt(LocalDateTime.now());
        testVoyage.setUpdatedAt(LocalDateTime.now());
        testVoyage.setVersion(1L);
    }

    @Test
    void createVoyage_ShouldReturnCreatedVoyage_WhenValidVoyage() {
        // Given
        Voyage newVoyage = new Voyage();
        newVoyage.setTitle("Nouveau Voyage");
        newVoyage.setDescription("Description du nouveau voyage");
        newVoyage.setPrice(new BigDecimal("1299.99"));
        newVoyage.setStartDate(LocalDateTime.now().plusDays(60));
        newVoyage.setEndDate(LocalDateTime.now().plusDays(67));
        newVoyage.setDurationDays(7);
        newVoyage.setDifficultyLevel("Facile");
        newVoyage.setMaxParticipants(15);
        newVoyage.setDestination(testDestination);

        when(voyageRepository.save(any(Voyage.class))).thenReturn(testVoyage);

        // When
        Voyage result = voyageService.createVoyage(newVoyage);

        // Then
        assertNotNull(result);
        assertEquals(testVoyage.getTitle(), result.getTitle());
        verify(voyageRepository).save(any(Voyage.class));
    }

    @Test
    void createVoyage_ShouldThrowBusinessRuleException_WhenStartDateInPast() {
        // Given
        Voyage newVoyage = new Voyage();
        newVoyage.setTitle("Voyage Passé");
        newVoyage.setStartDate(LocalDateTime.now().minusDays(1));
        newVoyage.setEndDate(LocalDateTime.now().plusDays(6));

        // When & Then
        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> voyageService.createVoyage(newVoyage)
        );
        assertEquals("La date de début doit être dans le futur", exception.getMessage());
    }

    @Test
    void createVoyage_ShouldThrowBusinessRuleException_WhenEndDateBeforeStartDate() {
        // Given
        Voyage newVoyage = new Voyage();
        newVoyage.setTitle("Voyage Invalide");
        newVoyage.setStartDate(LocalDateTime.now().plusDays(7));
        newVoyage.setEndDate(LocalDateTime.now().plusDays(5));

        // When & Then
        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> voyageService.createVoyage(newVoyage)
        );
        assertEquals("La date de fin doit être après la date de début", exception.getMessage());
    }

    @Test
    void updateVoyage_ShouldReturnUpdatedVoyage_WhenValidUpdate() {
        // Given
        Long voyageId = 1L;
        Voyage updateDetails = new Voyage();
        updateDetails.setTitle("Voyage Mis à Jour");
        updateDetails.setDescription("Nouvelle description");
        updateDetails.setPrice(new BigDecimal("1499.99"));

        when(voyageRepository.findById(voyageId)).thenReturn(Optional.of(testVoyage));
        when(voyageRepository.save(testVoyage)).thenReturn(testVoyage);

        // When
        Voyage result = voyageService.updateVoyage(voyageId, updateDetails);

        // Then
        assertNotNull(result);
        assertEquals("Voyage Mis à Jour", result.getTitle());
        assertEquals("Nouvelle description", result.getDescription());
        assertEquals(new BigDecimal("1499.99"), result.getPrice());
        verify(voyageRepository).save(testVoyage);
    }

    @Test
    void updateVoyage_ShouldThrowResourceNotFoundException_WhenVoyageNotFound() {
        // Given
        Long voyageId = 999L;
        Voyage updateDetails = new Voyage();

        when(voyageRepository.findById(voyageId)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> voyageService.updateVoyage(voyageId, updateDetails)
        );
        assertEquals("Voyage", exception.getResourceName());
        assertEquals(voyageId, exception.getResourceId());
    }

    @Test
    void updateVoyage_ShouldThrowOptimisticLockingException_WhenVersionMismatch() {
        // Given
        Long voyageId = 1L;
        Voyage updateDetails = new Voyage();
        updateDetails.setVersion(2L); // Version différente

        testVoyage.setVersion(1L);
        when(voyageRepository.findById(voyageId)).thenReturn(Optional.of(testVoyage));

        // When & Then
        OptimisticLockingException exception = assertThrows(
                OptimisticLockingException.class,
                () -> voyageService.updateVoyage(voyageId, updateDetails)
        );
        assertTrue(exception.getMessage().contains("conflit de modification"));
    }

    @Test
    void findVoyageById_ShouldReturnVoyage_WhenVoyageExists() {
        // Given
        Long voyageId = 1L;
        when(voyageRepository.findById(voyageId)).thenReturn(Optional.of(testVoyage));

        // When
        Optional<Voyage> result = voyageService.findVoyageById(voyageId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testVoyage, result.get());
    }

    @Test
    void findVoyageById_ShouldReturnEmpty_WhenVoyageNotFound() {
        // Given
        Long voyageId = 999L;
        when(voyageRepository.findById(voyageId)).thenReturn(Optional.empty());

        // When
        Optional<Voyage> result = voyageService.findVoyageById(voyageId);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void findAllVoyages_ShouldReturnPageOfVoyages() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<Voyage> voyages = Arrays.asList(testVoyage);
        Page<Voyage> voyagePage = new PageImpl<>(voyages, pageable, 1);

        when(voyageRepository.findAll(pageable)).thenReturn(voyagePage);

        // When
        Page<Voyage> result = voyageService.findAllVoyages(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(testVoyage, result.getContent().get(0));
    }

    @Test
    void findActiveVoyages_ShouldReturnActiveVoyages() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<Voyage> voyages = Arrays.asList(testVoyage);
        Page<Voyage> voyagePage = new PageImpl<>(voyages, pageable, 1);

        when(voyageRepository.findByIsActiveTrue(pageable)).thenReturn(voyagePage);

        // When
        Page<Voyage> result = voyageService.findActiveVoyages(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertTrue(result.getContent().get(0).getIsActive());
    }

    @Test
    void findFeaturedVoyages_ShouldReturnFeaturedVoyages() {
        // Given
        testVoyage.setIsFeatured(true);
        Pageable pageable = PageRequest.of(0, 10);
        List<Voyage> voyages = Arrays.asList(testVoyage);
        Page<Voyage> voyagePage = new PageImpl<>(voyages, pageable, 1);

        when(voyageRepository.findByIsFeaturedTrue(pageable)).thenReturn(voyagePage);

        // When
        Page<Voyage> result = voyageService.findFeaturedVoyages(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertTrue(result.getContent().get(0).getIsFeatured());
    }

    @Test
    void findVoyagesByDestination_ShouldReturnVoyagesForDestination() {
        // Given
        Long destinationId = 1L;
        Pageable pageable = PageRequest.of(0, 10);
        List<Voyage> voyages = Arrays.asList(testVoyage);
        Page<Voyage> voyagePage = new PageImpl<>(voyages, pageable, 1);

        when(voyageRepository.findByDestinationId(destinationId, pageable)).thenReturn(voyagePage);

        // When
        Page<Voyage> result = voyageService.findVoyagesByDestination(destinationId, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(destinationId, result.getContent().get(0).getDestination().getId());
    }

    @Test
    void searchVoyages_ShouldReturnMatchingVoyages() {
        // Given
        String searchTerm = "Paris";
        Pageable pageable = PageRequest.of(0, 10);
        List<Voyage> voyages = Arrays.asList(testVoyage);
        Page<Voyage> voyagePage = new PageImpl<>(voyages, pageable, 1);

        when(voyageRepository.searchVoyages(searchTerm, pageable)).thenReturn(voyagePage);

        // When
        Page<Voyage> result = voyageService.searchVoyages(searchTerm, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void deleteVoyage_ShouldDeleteVoyage_WhenVoyageExists() {
        // Given
        Long voyageId = 1L;
        when(voyageRepository.findById(voyageId)).thenReturn(Optional.of(testVoyage));
        doNothing().when(voyageRepository).delete(testVoyage);

        // When
        voyageService.deleteVoyage(voyageId);

        // Then
        verify(voyageRepository).delete(testVoyage);
    }

    @Test
    void deleteVoyage_ShouldThrowBusinessRuleException_WhenVoyageHasReservations() {
        // Given
        Long voyageId = 1L;
        when(voyageRepository.findById(voyageId)).thenReturn(Optional.of(testVoyage));
        when(voyageRepository.countReservationsByVoyageId(voyageId)).thenReturn(5L);

        // When & Then
        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> voyageService.deleteVoyage(voyageId)
        );
        assertEquals("Impossible de supprimer un voyage avec des réservations", exception.getMessage());
    }

    @Test
    void activateVoyage_ShouldActivateVoyage_WhenVoyageExists() {
        // Given
        Long voyageId = 1L;
        testVoyage.setIsActive(false);
        when(voyageRepository.findById(voyageId)).thenReturn(Optional.of(testVoyage));
        when(voyageRepository.save(testVoyage)).thenReturn(testVoyage);

        // When
        Voyage result = voyageService.activateVoyage(voyageId, true);

        // Then
        assertTrue(result.getIsActive());
        verify(voyageRepository).save(testVoyage);
    }

    @Test
    void setVoyageFeatured_ShouldSetFeaturedStatus_WhenVoyageExists() {
        // Given
        Long voyageId = 1L;
        when(voyageRepository.findById(voyageId)).thenReturn(Optional.of(testVoyage));
        when(voyageRepository.save(testVoyage)).thenReturn(testVoyage);

        // When
        Voyage result = voyageService.setVoyageFeatured(voyageId, true);

        // Then
        assertTrue(result.getIsFeatured());
        verify(voyageRepository).save(testVoyage);
    }

    @Test
    void checkAvailability_ShouldReturnTrue_WhenAvailable() {
        // Given
        Long voyageId = 1L;
        int participants = 10;

        when(voyageRepository.findById(voyageId)).thenReturn(Optional.of(testVoyage));
        when(voyageRepository.countActiveReservationsByVoyageId(voyageId)).thenReturn(5L);

        // When
        boolean result = voyageService.checkAvailability(voyageId, participants);

        // Then
        assertTrue(result);
    }

    @Test
    void checkAvailability_ShouldReturnFalse_WhenNotAvailable() {
        // Given
        Long voyageId = 1L;
        int participants = 20;

        when(voyageRepository.findById(voyageId)).thenReturn(Optional.of(testVoyage));
        when(voyageRepository.countActiveReservationsByVoyageId(voyageId)).thenReturn(15L);

        // When
        boolean result = voyageService.checkAvailability(voyageId, participants);

        // Then
        assertFalse(result);
    }

    @Test
    void checkAvailability_ShouldThrowResourceNotFoundException_WhenVoyageNotFound() {
        // Given
        Long voyageId = 999L;
        int participants = 10;

        when(voyageRepository.findById(voyageId)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> voyageService.checkAvailability(voyageId, participants)
        );
        assertEquals("Voyage", exception.getResourceName());
        assertEquals(voyageId, exception.getResourceId());
    }

    @Test
    void calculatePrice_ShouldReturnCorrectPrice_WhenValidRequest() {
        // Given
        Long voyageId = 1L;
        int participants = 2;
        List<Long> optionIds = Arrays.asList(1L, 2L);

        when(voyageRepository.findById(voyageId)).thenReturn(Optional.of(testVoyage));

        // When
        BigDecimal result = voyageService.calculatePrice(voyageId, participants, optionIds);

        // Then
        assertNotNull(result);
        // Prix attendu : 999.99 * 2 = 1999.98
        assertEquals(new BigDecimal("1999.98"), result);
    }

    @Test
    void addHotelToVoyage_ShouldAddHotel_WhenVoyageAndHotelExist() {
        // Given
        Long voyageId = 1L;
        Long hotelId = 2L;
        Hotel newHotel = new Hotel();
        newHotel.setId(hotelId);

        when(voyageRepository.findById(voyageId)).thenReturn(Optional.of(testVoyage));
        when(hotelRepository.findById(hotelId)).thenReturn(Optional.of(newHotel));
        when(voyageRepository.save(testVoyage)).thenReturn(testVoyage);

        // When
        Voyage result = voyageService.addHotelToVoyage(voyageId, hotelId);

        // Then
        assertNotNull(result);
        assertTrue(result.getHotels().stream().anyMatch(h -> h.getId().equals(hotelId)));
        verify(voyageRepository).save(testVoyage);
    }

    @Test
    void removeHotelFromVoyage_ShouldRemoveHotel_WhenVoyageAndHotelExist() {
        // Given
        Long voyageId = 1L;
        Long hotelId = 1L;

        when(voyageRepository.findById(voyageId)).thenReturn(Optional.of(testVoyage));
        when(voyageRepository.save(testVoyage)).thenReturn(testVoyage);

        // When
        Voyage result = voyageService.removeHotelFromVoyage(voyageId, hotelId);

        // Then
        assertNotNull(result);
        assertFalse(result.getHotels().stream().anyMatch(h -> h.getId().equals(hotelId)));
        verify(voyageRepository).save(testVoyage);
    }

    @Test
    void addFlightToVoyage_ShouldAddFlight_WhenVoyageAndFlightExist() {
        // Given
        Long voyageId = 1L;
        Long flightId = 2L;
        Flight newFlight = new Flight();
        newFlight.setId(flightId);

        when(voyageRepository.findById(voyageId)).thenReturn(Optional.of(testVoyage));
        when(flightRepository.findById(flightId)).thenReturn(Optional.of(newFlight));
        when(voyageRepository.save(testVoyage)).thenReturn(testVoyage);

        // When
        Voyage result = voyageService.addFlightToVoyage(voyageId, flightId);

        // Then
        assertNotNull(result);
        assertTrue(result.getFlights().stream().anyMatch(f -> f.getId().equals(flightId)));
        verify(voyageRepository).save(testVoyage);
    }

    @Test
    void removeFlightFromVoyage_ShouldRemoveFlight_WhenVoyageAndFlightExist() {
        // Given
        Long voyageId = 1L;
        Long flightId = 1L;

        when(voyageRepository.findById(voyageId)).thenReturn(Optional.of(testVoyage));
        when(voyageRepository.save(testVoyage)).thenReturn(testVoyage);

        // When
        Voyage result = voyageService.removeFlightFromVoyage(voyageId, flightId);

        // Then
        assertNotNull(result);
        assertFalse(result.getFlights().stream().anyMatch(f -> f.getId().equals(flightId)));
        verify(voyageRepository).save(testVoyage);
    }
}
