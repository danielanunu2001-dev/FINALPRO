package com.voyageconnect.service.impl;

import com.voyageconnect.entity.Voyage;
import com.voyageconnect.entity.Destination;
import com.voyageconnect.entity.Hotel;
import com.voyageconnect.entity.Flight;
import com.voyageconnect.exception.*;
import com.voyageconnect.repository.VoyageRepository;
import com.voyageconnect.repository.DestinationRepository;
import com.voyageconnect.repository.HotelRepository;
import com.voyageconnect.repository.FlightRepository;
import com.voyageconnect.repository.ReservationRepository;
import com.voyageconnect.service.VoyageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implémentation du service de gestion des voyages.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Service
@Transactional
public class VoyageServiceImpl implements VoyageService {

    private final VoyageRepository voyageRepository;
    private final DestinationRepository destinationRepository;
    private final HotelRepository hotelRepository;
    private final FlightRepository flightRepository;
    private final ReservationRepository reservationRepository;

    public VoyageServiceImpl(VoyageRepository voyageRepository, 
                           DestinationRepository destinationRepository,
                           HotelRepository hotelRepository,
                           FlightRepository flightRepository,
                           ReservationRepository reservationRepository) {
        this.voyageRepository = voyageRepository;
        this.destinationRepository = destinationRepository;
        this.hotelRepository = hotelRepository;
        this.flightRepository = flightRepository;
        this.reservationRepository = reservationRepository;
    }

    @Override
    public Voyage createVoyage(Voyage voyage) {
        // Vérifier que la destination existe
        if (voyage.getDestination() != null && voyage.getDestination().getId() != null) {
            Destination destination = destinationRepository.findById(voyage.getDestination().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Destination", voyage.getDestination().getId()));
            voyage.setDestination(destination);
        }

        // Valider les dates
        if (voyage.getStartDate() != null && voyage.getEndDate() != null) {
            if (voyage.getStartDate().isAfter(voyage.getEndDate())) {
                throw new BusinessRuleException("La date de début doit être antérieure à la date de fin");
            }
        }

        // Calculer la durée si non spécifiée
        if (voyage.getDurationDays() == null && voyage.getStartDate() != null && voyage.getEndDate() != null) {
            long days = java.time.Duration.between(voyage.getStartDate(), voyage.getEndDate()).toDays();
            voyage.setDurationDays((int) days);
        }

        // Initialiser les places disponibles si non spécifié
        if (voyage.getAvailablePlaces() == null && voyage.getMaxParticipants() != null) {
            voyage.setAvailablePlaces(voyage.getMaxParticipants());
        }

        return voyageRepository.save(voyage);
    }

    @Override
    public Voyage updateVoyage(Long id, Voyage voyageDetails) {
        Voyage voyage = findVoyageById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Voyage", id));

        // Mettre à jour les champs
        if (voyageDetails.getTitle() != null) {
            voyage.setTitle(voyageDetails.getTitle());
        }

        if (voyageDetails.getDescription() != null) {
            voyage.setDescription(voyageDetails.getDescription());
        }

        if (voyageDetails.getImageUrl() != null) {
            voyage.setImageUrl(voyageDetails.getImageUrl());
        }

        if (voyageDetails.getStartDate() != null) {
            voyage.setStartDate(voyageDetails.getStartDate());
        }

        if (voyageDetails.getEndDate() != null) {
            voyage.setEndDate(voyageDetails.getEndDate());
        }

        if (voyageDetails.getDurationDays() != null) {
            voyage.setDurationDays(voyageDetails.getDurationDays());
        }

        if (voyageDetails.getPrice() != null) {
            voyage.setPrice(voyageDetails.getPrice());
        }

        if (voyageDetails.getOriginalPrice() != null) {
            voyage.setOriginalPrice(voyageDetails.getOriginalPrice());
        }

        if (voyageDetails.getMaxParticipants() != null) {
            voyage.setMaxParticipants(voyageDetails.getMaxParticipants());
        }

        if (voyageDetails.getAvailablePlaces() != null) {
            voyage.setAvailablePlaces(voyageDetails.getAvailablePlaces());
        }

        if (voyageDetails.getDifficultyLevel() != null) {
            voyage.setDifficultyLevel(voyageDetails.getDifficultyLevel());
        }

        if (voyageDetails.getIncludedServices() != null) {
            voyage.setIncludedServices(voyageDetails.getIncludedServices());
        }

        if (voyageDetails.getExcludedServices() != null) {
            voyage.setExcludedServices(voyageDetails.getExcludedServices());
        }

        if (voyageDetails.getMeetingPoint() != null) {
            voyage.setMeetingPoint(voyageDetails.getMeetingPoint());
        }

        if (voyageDetails.getGuideIncluded() != null) {
            voyage.setGuideIncluded(voyageDetails.getGuideIncluded());
        }

        if (voyageDetails.getInsuranceIncluded() != null) {
            voyage.setInsuranceIncluded(voyageDetails.getInsuranceIncluded());
        }

        if (voyageDetails.getTransportIncluded() != null) {
            voyage.setTransportIncluded(voyageDetails.getTransportIncluded());
        }

        if (voyageDetails.getMealsIncluded() != null) {
            voyage.setMealsIncluded(voyageDetails.getMealsIncluded());
        }

        // Valider les dates après mise à jour
        if (voyage.getStartDate() != null && voyage.getEndDate() != null) {
            if (voyage.getStartDate().isAfter(voyage.getEndDate())) {
                throw new BusinessRuleException("La date de début doit être antérieure à la date de fin");
            }
        }

        return voyageRepository.save(voyage);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Voyage> findVoyageById(Long id) {
        return voyageRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Voyage> findAllActiveVoyages() {
        return voyageRepository.findByIsActiveTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Voyage> findAllVoyages() {
        return voyageRepository.findAll();
    }

    @Override
    public void deleteVoyage(Long id) {
        Voyage voyage = findVoyageById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Voyage", id));

        // Vérifier s'il y a des réservations
        long reservationCount = reservationRepository.countByVoyageId(id);
        if (reservationCount > 0) {
            throw new BusinessRuleException("Impossible de supprimer un voyage avec des réservations existantes");
        }

        voyageRepository.delete(voyage);
    }

    @Override
    public Voyage toggleVoyageStatus(Long id, boolean active) {
        Voyage voyage = findVoyageById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Voyage", id));
        
        voyage.setIsActive(active);
        return voyageRepository.save(voyage);
    }

    @Override
    public Voyage toggleVoyageFeatured(Long id, boolean featured) {
        Voyage voyage = findVoyageById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Voyage", id));
        
        voyage.setIsFeatured(featured);
        return voyageRepository.save(voyage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Voyage> findVoyagesByDestination(Long destinationId) {
        return voyageRepository.findByDestinationId(destinationId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Voyage> findVoyagesByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return voyageRepository.findByPriceRange(minPrice, maxPrice);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Voyage> searchVoyages(String searchTerm) {
        return voyageRepository.findBySearchTerm(searchTerm);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Voyage> searchVoyagesWithFilters(Long destinationId, BigDecimal minPrice, BigDecimal maxPrice,
                                               String difficultyLevel, Integer minDuration, Integer maxDuration) {
        return voyageRepository.findVoyagesWithFilters(destinationId, minPrice, maxPrice, 
                                                     difficultyLevel, minDuration, maxDuration);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Voyage> findUpcomingVoyages(LocalDateTime fromDate, LocalDateTime toDate) {
        return voyageRepository.findUpcomingVoyages(fromDate, toDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Voyage> findFeaturedVoyages() {
        return voyageRepository.findByIsFeaturedTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Voyage> findVoyagesWithDiscount() {
        return voyageRepository.findVoyagesWithDiscount();
    }

    @Override
    public Voyage updateAvailablePlaces(Long voyageId, int placesChange) {
        Voyage voyage = findVoyageById(voyageId)
                .orElseThrow(() -> new ResourceNotFoundException("Voyage", voyageId));

        Integer currentPlaces = voyage.getAvailablePlaces();
        if (currentPlaces == null) {
            currentPlaces = voyage.getMaxParticipants();
        }

        int newPlaces = currentPlaces + placesChange;

        if (newPlaces < 0) {
            throw new InsufficientAvailabilityException("places", Math.abs(placesChange), currentPlaces);
        }

        if (voyage.getMaxParticipants() != null && newPlaces > voyage.getMaxParticipants()) {
            throw new BusinessRuleException("Le nombre de places disponibles ne peut pas dépasser le maximum de participants");
        }

        voyage.setAvailablePlaces(newPlaces);
        return voyageRepository.save(voyage);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkAvailability(Long voyageId, int numberOfParticipants) {
        Optional<Voyage> voyageOpt = voyageRepository.findById(voyageId);
        if (voyageOpt.isEmpty()) {
            throw new ResourceNotFoundException("Voyage", voyageId);
        }

        Voyage voyage = voyageOpt.get();
        
        // Vérifier que le voyage est actif
        if (!voyage.getIsActive()) {
            return false;
        }

        // Vérifier les places disponibles
        Integer availablePlaces = voyage.getAvailablePlaces();
        if (availablePlaces != null) {
            return availablePlaces >= numberOfParticipants;
        }

        // Si pas de limite de places spécifiée, vérifier le maximum de participants
        if (voyage.getMaxParticipants() != null) {
            return voyage.getMaxParticipants() >= numberOfParticipants;
        }

        // Pas de limite de places
        return true;
    }

    @Override
    public Voyage addHotelToVoyage(Long voyageId, Long hotelId) {
        Voyage voyage = findVoyageById(voyageId)
                .orElseThrow(() -> new ResourceNotFoundException("Voyage", voyageId));

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", hotelId));

        voyage.addHotel(hotel);
        return voyageRepository.save(voyage);
    }

    @Override
    public Voyage removeHotelFromVoyage(Long voyageId, Long hotelId) {
        Voyage voyage = findVoyageById(voyageId)
                .orElseThrow(() -> new ResourceNotFoundException("Voyage", voyageId));

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", hotelId));

        voyage.removeHotel(hotel);
        return voyageRepository.save(voyage);
    }

    @Override
    public Voyage addFlightToVoyage(Long voyageId, Long flightId) {
        Voyage voyage = findVoyageById(voyageId)
                .orElseThrow(() -> new ResourceNotFoundException("Voyage", voyageId));

        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", flightId));

        voyage.addFlight(flight);
        return voyageRepository.save(voyage);
    }

    @Override
    public Voyage removeFlightFromVoyage(Long voyageId, Long flightId) {
        Voyage voyage = findVoyageById(voyageId)
                .orElseThrow(() -> new ResourceNotFoundException("Voyage", voyageId));

        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", flightId));

        voyage.removeFlight(flight);
        return voyageRepository.save(voyage);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateTotalPrice(Long voyageId, int numberOfParticipants, List<String> options) {
        Voyage voyage = findVoyageById(voyageId)
                .orElseThrow(() -> new ResourceNotFoundException("Voyage", voyageId));

        BigDecimal totalPrice = voyage.getPrice().multiply(BigDecimal.valueOf(numberOfParticipants));

        // TODO: Ajouter la logique pour les options supplémentaires
        // if (options != null) {
        //     for (String option : options) {
        //         totalPrice = totalPrice.add(calculateOptionPrice(option, numberOfParticipants));
        //     }
        // }

        return totalPrice;
    }

    @Override
    @Transactional(readOnly = true)
    public long countVoyagesByDestination(Long destinationId) {
        return voyageRepository.countByDestinationId(destinationId);
    }
}
