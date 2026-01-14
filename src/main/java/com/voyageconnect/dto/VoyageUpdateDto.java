package com.voyageconnect.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO pour la mise à jour d'un voyage.
 * 
 * Contient les informations modifiables d'un voyage avec des validations
 * spécifiques pour cette opération de mise à jour.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
public class VoyageUpdateDto {

    @Size(max = 200, message = "Le titre ne peut pas dépasser 200 caractères")
    private String title;

    @Size(max = 2000, message = "La description ne peut pas dépasser 2000 caractères")
    private String description;

    @Positive(message = "L'ID de la destination doit être positif")
    private Long destinationId;

    @DecimalMin(value = "0.0", inclusive = false, message = "Le prix doit être supérieur à 0")
    @Digits(integer = 6, fraction = 2, message = "Le prix doit avoir au maximum 6 chiffres entiers et 2 décimales")
    private BigDecimal price;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime startDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime endDate;

    @Min(value = 1, message = "La durée doit être d'au moins 1 jour")
    @Max(value = 365, message = "La durée ne peut pas dépasser 365 jours")
    private Integer durationDays;

    @Pattern(regexp = "^(Facile|Moyen|Difficile)$", message = "Le niveau de difficulté doit être Facile, Moyen ou Difficile")
    private String difficultyLevel;

    @Min(value = 1, message = "Le nombre de participants minimum est 1")
    @Max(value = 1000, message = "Le nombre de participants maximum est 1000")
    private Integer maxParticipants;

    private Boolean isActive;
    private Boolean isFeatured;

    @URL(message = "L'URL de l'image doit être valide")
    private String imageUrl;

    @Size(max = 1000, message = "Les services inclus ne peuvent pas dépasser 1000 caractères")
    private String includedServices;

    @Size(max = 1000, message = "Les services exclus ne peuvent pas dépasser 1000 caractères")
    private String excludedServices;

    private Boolean guideIncluded;
    private Boolean insuranceIncluded;
    private Boolean transportIncluded;
    private Boolean mealsIncluded;

    @Valid
    private List<Long> hotelIds;

    @Valid
    private List<Long> flightIds;

    private Long version;

    // Constructeurs
    public VoyageUpdateDto() {}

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

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
