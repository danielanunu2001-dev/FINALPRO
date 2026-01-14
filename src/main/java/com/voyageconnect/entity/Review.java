package com.voyageconnect.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entité représentant un avis/évaluation d'un service.
 * 
 * Cette entité gère les évaluations laissées par les clients
 * pour les voyages, hôtels et vols.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Entity
@Table(name = "reviews")
@EntityListeners(AuditingEntityListener.class)
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "La note est obligatoire")
    @DecimalMin(value = "1.0", message = "La note doit être au moins 1.0")
    @DecimalMax(value = "5.0", message = "La note ne peut pas dépasser 5.0")
    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal rating;

    @Size(max = 2000, message = "Le commentaire ne peut pas dépasser 2000 caractères")
    @Column(length = 2000)
    private String comment;

    @Column(name = "is_verified")
    private Boolean isVerified = false;

    @Column(name = "helpful_count")
    private Integer helpfulCount = 0;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voyage_id")
    private Voyage voyage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hotel_id")
    private Hotel hotel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flight_id")
    private Flight flight;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id")
    private Reservation reservation;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructeurs
    public Review() {}

    public Review(User user, BigDecimal rating, String comment) {
        this.user = user;
        this.rating = rating;
        this.comment = comment;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Boolean getIsVerified() {
        return isVerified;
    }

    public void setIsVerified(Boolean isVerified) {
        this.isVerified = isVerified;
    }

    public Integer getHelpfulCount() {
        return helpfulCount;
    }

    public void setHelpfulCount(Integer helpfulCount) {
        this.helpfulCount = helpfulCount;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Voyage getVoyage() {
        return voyage;
    }

    public void setVoyage(Voyage voyage) {
        this.voyage = voyage;
    }

    public Hotel getHotel() {
        return hotel;
    }

    public void setHotel(Hotel hotel) {
        this.hotel = hotel;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Méthodes utilitaires
    public void verify() {
        this.isVerified = true;
    }

    public void markHelpful() {
        this.helpfulCount++;
    }

    public String getServiceName() {
        if (voyage != null) return voyage.getTitle();
        if (hotel != null) return hotel.getName();
        if (flight != null) return flight.getFlightNumber();
        return "N/A";
    }

    public String getReviewType() {
        if (voyage != null) return "VOYAGE";
        if (hotel != null) return "HOTEL";
        if (flight != null) return "FLIGHT";
        return "UNKNOWN";
    }

    public boolean isPositive() {
        return rating != null && rating.compareTo(BigDecimal.valueOf(3.0)) >= 0;
    }

    public boolean isExcellent() {
        return rating != null && rating.compareTo(BigDecimal.valueOf(4.5)) >= 0;
    }

    public String getRatingStars() {
        if (rating == null) return "";
        int stars = rating.intValue();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < stars; i++) {
            sb.append("★");
        }
        if (rating.remainder(BigDecimal.ONE).compareTo(BigDecimal.ZERO) > 0) {
            sb.append("☆");
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Review review = (Review) o;
        return id != null ? id.equals(review.id) : review.id == null;
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "Review{" +
                "id=" + id +
                ", rating=" + rating +
                ", user=" + user +
                ", isVerified=" + isVerified +
                ", createdAt=" + createdAt +
                '}';
    }
}
