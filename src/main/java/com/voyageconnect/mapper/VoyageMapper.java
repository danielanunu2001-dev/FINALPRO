package com.voyageconnect.mapper;

import com.voyageconnect.dto.VoyageDto;
import com.voyageconnect.dto.VoyageCreateDto;
import com.voyageconnect.dto.VoyageUpdateDto;
import com.voyageconnect.entity.Voyage;
import com.voyageconnect.entity.Destination;
import com.voyageconnect.entity.Hotel;
import com.voyageconnect.entity.Flight;
import com.voyageconnect.service.DestinationService;
import com.voyageconnect.service.HotelService;
import com.voyageconnect.service.FlightService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper pour la conversion entre les entités Voyage et les DTOs.
 * 
 * Gère la transformation des données entre les objets métier
 * et les objets de transfert pour les API.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Component
public class VoyageMapper {

    private final DestinationService destinationService;
    private final HotelService hotelService;
    private final FlightService flightService;

    public VoyageMapper(DestinationService destinationService, 
                       HotelService hotelService,
                       FlightService flightService) {
        this.destinationService = destinationService;
        this.hotelService = hotelService;
        this.flightService = flightService;
    }

    /**
     * Convertit une entité Voyage en VoyageDto.
     * 
     * @param voyage l'entité à convertir
     * @return le DTO correspondant
     */
    public VoyageDto toDto(Voyage voyage) {
        if (voyage == null) {
            return null;
        }

        VoyageDto dto = new VoyageDto();
        dto.setId(voyage.getId());
        dto.setTitle(voyage.getTitle());
        dto.setDescription(voyage.getDescription());
        dto.setPrice(voyage.getPrice());
        dto.setOriginalPrice(voyage.getOriginalPrice());
        dto.setDiscountPercentage(voyage.getDiscountPercentage());
        dto.setStartDate(voyage.getStartDate());
        dto.setEndDate(voyage.getEndDate());
        dto.setDurationDays(voyage.getDurationDays());
        dto.setDifficultyLevel(voyage.getDifficultyLevel());
        dto.setMaxParticipants(voyage.getMaxParticipants());
        dto.setCurrentParticipants(voyage.getCurrentParticipants());
        dto.setIsActive(voyage.getIsActive());
        dto.setIsFeatured(voyage.getIsFeatured());
        dto.setRating(voyage.getRating());
        dto.setReviewCount(voyage.getReviewCount());
        dto.setImageUrl(voyage.getImageUrl());
        dto.setIncludedServices(voyage.getIncludedServices());
        dto.setExcludedServices(voyage.getExcludedServices());
        dto.setGuideIncluded(voyage.getGuideIncluded());
        dto.setInsuranceIncluded(voyage.getInsuranceIncluded());
        dto.setTransportIncluded(voyage.getTransportIncluded());
        dto.setMealsIncluded(voyage.getMealsIncluded());
        dto.setCreatedAt(voyage.getCreatedAt());
        dto.setUpdatedAt(voyage.getUpdatedAt());
        dto.setVersion(voyage.getVersion());

        // Mapper la destination
        if (voyage.getDestination() != null) {
            dto.setDestination(new DestinationMapper().toDto(voyage.getDestination()));
        }

        return dto;
    }

    /**
     * Convertit une liste d'entités Voyage en liste de VoyageDto.
     * 
     * @param voyages la liste d'entités
     * @return la liste de DTOs
     */
    public List<VoyageDto> toDtoList(List<Voyage> voyages) {
        return voyages.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Convertit un VoyageCreateDto en entité Voyage.
     * 
     * @param createDto le DTO de création
     * @return l'entité correspondante
     */
    public Voyage toEntity(VoyageCreateDto createDto) {
        if (createDto == null) {
            return null;
        }

        Voyage voyage = new Voyage();
        voyage.setTitle(createDto.getTitle());
        voyage.setDescription(createDto.getDescription());
        voyage.setPrice(createDto.getPrice());
        voyage.setStartDate(createDto.getStartDate());
        voyage.setEndDate(createDto.getEndDate());
        voyage.setDurationDays(createDto.getDurationDays());
        voyage.setDifficultyLevel(createDto.getDifficultyLevel());
        voyage.setMaxParticipants(createDto.getMaxParticipants());
        voyage.setIsActive(createDto.getIsActive());
        voyage.setIsFeatured(createDto.getIsFeatured());
        voyage.setImageUrl(createDto.getImageUrl());
        voyage.setIncludedServices(createDto.getIncludedServices());
        voyage.setExcludedServices(createDto.getExcludedServices());
        voyage.setGuideIncluded(createDto.getGuideIncluded());
        voyage.setInsuranceIncluded(createDto.getInsuranceIncluded());
        voyage.setTransportIncluded(createDto.getTransportIncluded());
        voyage.setMealsIncluded(createDto.getMealsIncluded());

        // Récupérer la destination
        if (createDto.getDestinationId() != null) {
            destinationService.findDestinationById(createDto.getDestinationId())
                    .ifPresent(voyage::setDestination);
        }

        // Ajouter les hôtels
        if (createDto.getHotelIds() != null) {
            List<Hotel> hotels = createDto.getHotelIds().stream()
                    .map(hotelService::findHotelById)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toList());
            voyage.setHotels(hotels);
        }

        // Ajouter les vols
        if (createDto.getFlightIds() != null) {
            List<Flight> flights = createDto.getFlightIds().stream()
                    .map(flightService::findFlightById)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toList());
            voyage.setFlights(flights);
        }

        return voyage;
    }

    /**
     * Met à jour une entité Voyage à partir d'un VoyageUpdateDto.
     * 
     * @param voyage l'entité à mettre à jour
     * @param updateDto le DTO de mise à jour
     * @return l'entité mise à jour
     */
    public Voyage updateEntity(Voyage voyage, VoyageUpdateDto updateDto) {
        if (voyage == null || updateDto == null) {
            return voyage;
        }

        // Mettre à jour les champs non nuls
        if (updateDto.getTitle() != null) {
            voyage.setTitle(updateDto.getTitle());
        }
        if (updateDto.getDescription() != null) {
            voyage.setDescription(updateDto.getDescription());
        }
        if (updateDto.getPrice() != null) {
            voyage.setPrice(updateDto.getPrice());
        }
        if (updateDto.getStartDate() != null) {
            voyage.setStartDate(updateDto.getStartDate());
        }
        if (updateDto.getEndDate() != null) {
            voyage.setEndDate(updateDto.getEndDate());
        }
        if (updateDto.getDurationDays() != null) {
            voyage.setDurationDays(updateDto.getDurationDays());
        }
        if (updateDto.getDifficultyLevel() != null) {
            voyage.setDifficultyLevel(updateDto.getDifficultyLevel());
        }
        if (updateDto.getMaxParticipants() != null) {
            voyage.setMaxParticipants(updateDto.getMaxParticipants());
        }
        if (updateDto.getIsActive() != null) {
            voyage.setIsActive(updateDto.getIsActive());
        }
        if (updateDto.getIsFeatured() != null) {
            voyage.setIsFeatured(updateDto.getIsFeatured());
        }
        if (updateDto.getImageUrl() != null) {
            voyage.setImageUrl(updateDto.getImageUrl());
        }
        if (updateDto.getIncludedServices() != null) {
            voyage.setIncludedServices(updateDto.getIncludedServices());
        }
        if (updateDto.getExcludedServices() != null) {
            voyage.setExcludedServices(updateDto.getExcludedServices());
        }
        if (updateDto.getGuideIncluded() != null) {
            voyage.setGuideIncluded(updateDto.getGuideIncluded());
        }
        if (updateDto.getInsuranceIncluded() != null) {
            voyage.setInsuranceIncluded(updateDto.getInsuranceIncluded());
        }
        if (updateDto.getTransportIncluded() != null) {
            voyage.setTransportIncluded(updateDto.getTransportIncluded());
        }
        if (updateDto.getMealsIncluded() != null) {
            voyage.setMealsIncluded(updateDto.getMealsIncluded());
        }

        // Mettre à jour la destination si spécifiée
        if (updateDto.getDestinationId() != null) {
            destinationService.findDestinationById(updateDto.getDestinationId())
                    .ifPresent(voyage::setDestination);
        }

        // Mettre à jour les hôtels si spécifiés
        if (updateDto.getHotelIds() != null) {
            List<Hotel> hotels = updateDto.getHotelIds().stream()
                    .map(hotelService::findHotelById)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toList());
            voyage.setHotels(hotels);
        }

        // Mettre à jour les vols si spécifiés
        if (updateDto.getFlightIds() != null) {
            List<Flight> flights = updateDto.getFlightIds().stream()
                    .map(flightService::findFlightById)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toList());
            voyage.setFlights(flights);
        }

        return voyage;
    }

    /**
     * Applique une promotion à un voyage.
     * 
     * @param voyage le voyage à mettre à jour
     * @param discountPercentage pourcentage de réduction
     * @return le voyage mis à jour
     */
    public Voyage applyDiscount(Voyage voyage, Double discountPercentage) {
        if (voyage == null || discountPercentage == null || discountPercentage <= 0) {
            return voyage;
        }

        // Sauvegarder le prix original
        if (voyage.getOriginalPrice() == null) {
            voyage.setOriginalPrice(voyage.getPrice());
        }

        // Calculer le nouveau prix
        BigDecimal discountAmount = voyage.getPrice().multiply(
                BigDecimal.valueOf(discountPercentage / 100.0));
        BigDecimal newPrice = voyage.getPrice().subtract(discountAmount);
        
        voyage.setPrice(newPrice);
        voyage.setDiscountPercentage(discountPercentage);

        return voyage;
    }

    /**
     * Annule une promotion sur un voyage.
     * 
     * @param voyage le voyage à mettre à jour
     * @return le voyage mis à jour
     */
    public Voyage removeDiscount(Voyage voyage) {
        if (voyage == null || voyage.getOriginalPrice() == null) {
            return voyage;
        }

        voyage.setPrice(voyage.getOriginalPrice());
        voyage.setOriginalPrice(null);
        voyage.setDiscountPercentage(null);

        return voyage;
    }

    /**
     * Crée une copie partielle du DTO pour les mises à jour partielles.
     * 
     * @param source le DTO source
     * @return le DTO partiel
     */
    public VoyageUpdateDto toPartialUpdateDto(VoyageDto source) {
        if (source == null) {
            return null;
        }

        VoyageUpdateDto updateDto = new VoyageUpdateDto();
        updateDto.setTitle(source.getTitle());
        updateDto.setDescription(source.getDescription());
        updateDto.setPrice(source.getPrice());
        updateDto.setStartDate(source.getStartDate());
        updateDto.setEndDate(source.getEndDate());
        updateDto.setDurationDays(source.getDurationDays());
        updateDto.setDifficultyLevel(source.getDifficultyLevel());
        updateDto.setMaxParticipants(source.getMaxParticipants());
        updateDto.setIsActive(source.getIsActive());
        updateDto.setIsFeatured(source.getIsFeatured());
        updateDto.setImageUrl(source.getImageUrl());
        updateDto.setIncludedServices(source.getIncludedServices());
        updateDto.setExcludedServices(source.getExcludedServices());
        updateDto.setGuideIncluded(source.getGuideIncluded());
        updateDto.setInsuranceIncluded(source.getInsuranceIncluded());
        updateDto.setTransportIncluded(source.getTransportIncluded());
        updateDto.setMealsIncluded(source.getMealsIncluded());
        updateDto.setVersion(source.getVersion());

        if (source.getDestination() != null) {
            updateDto.setDestinationId(source.getDestination().getId());
        }

        return updateDto;
    }
}
