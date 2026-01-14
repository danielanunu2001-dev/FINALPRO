package com.voyageconnect.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO pour la création d'un voyage.
 * 
 * Contient les informations nécessaires à la création d'un nouveau voyage
 * avec des validations spécifiques pour cette opération.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
public class VoyageCreateDto {

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 200, message = "Le titre ne peut pas dépasser 200 caractères")
    private String title;

    @NotBlank(message = "La description est obligatoire")
    @Size(max = 2000, message = "La description ne peut pas dépasser 2000 caractères")
    private String description;

    @NotNull(message = "L'ID de la destination est obligatoire")
    @Positive(message = "L'ID de la destination doit être positif")
    private Long destinationId;

    @NotNull(message = "Le prix est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le prix doit être supérieur à 0")
    @Digits(integer = 6, fraction = 2, message = "Le prix doit avoir au maximum 6 chiffres entiers et 2 décimales")
    private BigDecimal price;

    @NotNull(message = "La date de début est obligatoire")
    @Future(message = "La date de début doit être dans le futur")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime startDate;

    @NotNull(message = "La date de fin est obligatoire")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime endDate;

    @NotNull(message = "La durée est obligatoire")
    @Min(value = 1, message = "La durée doit être d'au moins 1 jour")
    @Max(value = 365, message = "La durée ne peut pas dépasser 365 jours")
    private Integer durationDays;

    @NotBlank(message = "Le niveau de difficulté est obligatoire")
    @Pattern(regexp = "^(Facile|Moyen|Difficile)$", message = "Le niveau de difficulté doit être Facile, Moyen ou Difficile")
    private String difficultyLevel;

    @NotNull(message = "Le nombre maximum de participants est obligatoire")
    @Min(value = 1, message = "Le nombre de participants minimum est 1")
    @Max(value = 1000, message = "Le nombre de participants maximum est 1000")
    private Integer maxParticipants;

    private Boolean isActive = true;
    private Boolean isFeatured = false;

    @URL(message = "L'URL de l'image doit être valide")
    private String imageUrl;

    @Size(max = 1000, message = "Les services inclus ne peuvent pas dépasser 1000 caractères")
    private String includedServices;

    @Size(max = 1000, message = "Les services exclus ne peuvent pas dépasser 1000 caractères")
    private String excludedServices;

    private Boolean guideIncluded = false;
    private Boolean insuranceIncluded = false;
    private Boolean transportIncluded = false;
    private Boolean mealsIncluded = false;

    @Valid
    private List<Long> hotelIds;

    @Valid
    private List<Long> flightIds;

    // Constructeurs
    public VoyageCreateDto() {}

    // Getters et Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getDestinationId() {
        return destinationId;
    }

    public void setDestinationId(Long destinationId) {
        this.destinationId = destinationId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public Integer getDurationDays() {
        return durationDays;
    }

    public void setDurationDays(Integer durationDays) {
        this.durationDays = durationDays;
    }

    public String getDifficultyLevel() {
        return difficultyLevel;
    }

    public void setDifficultyLevel(String difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }

    public Integer getMaxParticipants() {
        return maxParticipants;
    }

    public void setMaxParticipants(Integer maxParticipants) {
        this.maxParticipants = maxParticipants;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsFeatured() {
        return isFeatured;
    }

    public void setIsFeatured(Boolean isFeatured) {
        this.isFeatured = isFeatured;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getIncludedServices() {
        return includedServices;
    }

    public void setIncludedServices(String includedServices) {
        this.includedServices = includedServices;
    }

    public String getExcludedServices() {
        return excludedServices;
    }

    public void setExcludedServices(String excludedServices) {
        this.excludedServices = excludedServices;
    }

    public Boolean getGuideIncluded() {
        return guideIncluded;
    }

    public void setGuideIncluded(Boolean guideIncluded) {
        this.guideIncluded = guideIncluded;
    }

    public Boolean getInsuranceIncluded() {
        return insuranceIncluded;
    }

    public void setInsuranceIncluded(Boolean insuranceIncluded) {
        this.insuranceIncluded = insuranceIncluded;
    }

    public Boolean getTransportIncluded() {
        return transportIncluded;
    }

    public void setTransportIncluded(Boolean transportIncluded) {
        this.transportIncluded = transportIncluded;
    }

    public Boolean getMealsIncluded() {
        return mealsIncluded;
    }

    public void setMealsIncluded(Boolean mealsIncluded) {
        this.mealsIncluded = mealsIncluded;
    }

    public List<Long> getHotelIds() {
        return hotelIds;
    }

    public void setHotelIds(List<Long> hotelIds) {
        this.hotelIds = hotelIds;
    }

    public List<Long> getFlightIds() {
        return flightIds;
    }

    public void setFlightIds(List<Long> flightIds) {
        this.flightIds = flightIds;
    }
}
