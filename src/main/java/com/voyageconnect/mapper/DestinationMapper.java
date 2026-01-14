package com.voyageconnect.mapper;

import com.voyageconnect.dto.DestinationDto;
import com.voyageconnect.entity.Destination;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper pour la conversion entre les entités Destination et les DTOs.
 * 
 * Gère la transformation des données entre les objets métier
 * et les objets de transfert pour les API.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
public class DestinationMapper {

    /**
     * Convertit une entité Destination en DestinationDto.
     * 
     * @param destination l'entité à convertir
     * @return le DTO correspondant
     */
    public DestinationDto toDto(Destination destination) {
        if (destination == null) {
            return null;
        }

        DestinationDto dto = new DestinationDto();
        dto.setId(destination.getId());
        dto.setCity(destination.getCity());
        dto.setCountry(destination.getCountry());
        dto.setDescription(destination.getDescription());
        dto.setImageUrl(destination.getImageUrl());
        dto.setLatitude(destination.getLatitude());
        dto.setLongitude(destination.getLongitude());
        dto.setTimezone(destination.getTimezone());
        dto.setCurrency(destination.getCurrency());
        dto.setLanguage(destination.getLanguage());
        dto.setIsActive(destination.getIsActive());
        dto.setCreatedAt(destination.getCreatedAt());
        dto.setUpdatedAt(destination.getUpdatedAt());
        dto.setVersion(destination.getVersion());

        // Calculer les statistiques si disponibles
        if (destination.getVoyages() != null) {
            dto.setVoyageCount(destination.getVoyages().size());
            
            // Calculer la note moyenne
            Double averageRating = destination.getVoyages().stream()
                    .filter(v -> v.getRating() != null)
                    .mapToDouble(v -> v.getRating())
                    .average()
                    .orElse(null);
            dto.setAverageRating(averageRating);
        }

        return dto;
    }

    /**
     * Convertit une liste d'entités Destination en liste de DestinationDto.
     * 
     * @param destinations la liste d'entités
     * @return la liste de DTOs
     */
    public List<DestinationDto> toDtoList(List<Destination> destinations) {
        return destinations.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Convertit un DestinationDto en entité Destination.
     * 
     * @param dto le DTO à convertir
     * @return l'entité correspondante
     */
    public Destination toEntity(DestinationDto dto) {
        if (dto == null) {
            return null;
        }

        Destination destination = new Destination();
        destination.setCity(dto.getCity());
        destination.setCountry(dto.getCountry());
        destination.setDescription(dto.getDescription());
        destination.setImageUrl(dto.getImageUrl());
        destination.setLatitude(dto.getLatitude());
        destination.setLongitude(dto.getLongitude());
        destination.setTimezone(dto.getTimezone());
        destination.setCurrency(dto.getCurrency());
        destination.setLanguage(dto.getLanguage());
        destination.setIsActive(dto.getIsActive());

        return destination;
    }

    /**
     * Met à jour une entité Destination à partir d'un DestinationDto.
     * 
     * @param destination l'entité à mettre à jour
     * @param dto le DTO avec les nouvelles données
     * @return l'entité mise à jour
     */
    public Destination updateEntity(Destination destination, DestinationDto dto) {
        if (destination == null || dto == null) {
            return destination;
        }

        // Mettre à jour les champs non nuls
        if (dto.getCity() != null) {
            destination.setCity(dto.getCity());
        }
        if (dto.getCountry() != null) {
            destination.setCountry(dto.getCountry());
        }
        if (dto.getDescription() != null) {
            destination.setDescription(dto.getDescription());
        }
        if (dto.getImageUrl() != null) {
            destination.setImageUrl(dto.getImageUrl());
        }
        if (dto.getLatitude() != null) {
            destination.setLatitude(dto.getLatitude());
        }
        if (dto.getLongitude() != null) {
            destination.setLongitude(dto.getLongitude());
        }
        if (dto.getTimezone() != null) {
            destination.setTimezone(dto.getTimezone());
        }
        if (dto.getCurrency() != null) {
            destination.setCurrency(dto.getCurrency());
        }
        if (dto.getLanguage() != null) {
            destination.setLanguage(dto.getLanguage());
        }
        if (dto.getIsActive() != null) {
            destination.setIsActive(dto.getIsActive());
        }

        return destination;
    }

    /**
     * Crée un DTO résumé pour les listes.
     * 
     * @param destination l'entité source
     * @return le DTO résumé
     */
    public DestinationDto toSummaryDto(Destination destination) {
        if (destination == null) {
            return null;
        }

        DestinationDto dto = new DestinationDto();
        dto.setId(destination.getId());
        dto.setCity(destination.getCity());
        dto.setCountry(destination.getCountry());
        dto.setImageUrl(destination.getImageUrl());
        dto.setIsActive(destination.getIsActive());

        if (destination.getVoyages() != null) {
            dto.setVoyageCount(destination.getVoyages().size());
        }

        return dto;
    }

    /**
     * Crée une liste de DTOs résumés.
     * 
     * @param destinations la liste d'entités
     * @return la liste de DTOs résumés
     */
    public List<DestinationDto> toSummaryDtoList(List<Destination> destinations) {
        return destinations.stream()
                .map(this::toSummaryDto)
                .collect(Collectors.toList());
    }
}
