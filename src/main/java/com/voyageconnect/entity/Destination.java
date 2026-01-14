package com.voyageconnect.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Entité représentant une destination de voyage.
 * 
 * Cette entité contient les informations sur les villes/countries
 * qui peuvent être visitées dans le cadre des voyages proposés.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Entity
@Table(name = "destinations", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"city", "country"}))
@EntityListeners(AuditingEntityListener.class)
public class Destination {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "La ville est obligatoire")
    @Size(max = 100, message = "Le nom de la ville ne peut pas dépasser 100 caractères")
    @Column(nullable = false, length = 100)
    private String city;

    @NotBlank(message = "Le pays est obligatoire")
    @Size(max = 100, message = "Le nom du pays ne peut pas dépasser 100 caractères")
    @Column(nullable = false, length = 100)
    private String country;

    @Column(length = 500)
    private String description;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "timezone", length = 50)
    private String timezone;

    @Column(name = "currency", length = 3)
    private String currency;

    @Column(name = "language", length = 10)
    private String language;

    @Version
    private Long version;

    @OneToMany(mappedBy = "destination", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Voyage> voyages = new HashSet<>();

    @OneToMany(mappedBy = "destination", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Hotel> hotels = new HashSet<>();

    @OneToMany(mappedBy = "destination", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Flight> flights = new HashSet<>();

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructeurs
    public Destination() {}

    public Destination(String city, String country) {
        this.city = city;
        this.country = country;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public Set<Voyage> getVoyages() {
        return voyages;
    }

    public void setVoyages(Set<Voyage> voyages) {
        this.voyages = voyages;
    }

    public Set<Hotel> getHotels() {
        return hotels;
    }

    public void setHotels(Set<Hotel> hotels) {
        this.hotels = hotels;
    }

    public Set<Flight> getFlights() {
        return flights;
    }

    public void setFlights(Set<Flight> flights) {
        this.flights = flights;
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
    public void addVoyage(Voyage voyage) {
        voyages.add(voyage);
        voyage.setDestination(this);
    }

    public void removeVoyage(Voyage voyage) {
        voyages.remove(voyage);
        voyage.setDestination(null);
    }

    public void addHotel(Hotel hotel) {
        hotels.add(hotel);
        hotel.setDestination(this);
    }

    public void removeHotel(Hotel hotel) {
        hotels.remove(hotel);
        hotel.setDestination(null);
    }

    public void addFlight(Flight flight) {
        flights.add(flight);
        flight.setDestination(this);
    }

    public void removeFlight(Flight flight) {
        flights.remove(flight);
        flight.setDestination(null);
    }

    public String getDisplayName() {
        return city + ", " + country;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Destination that = (Destination) o;
        return id != null ? id.equals(that.id) : that.id == null;
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "Destination{" +
                "id=" + id +
                ", city='" + city + '\'' +
                ", country='" + country + '\'' +
                ", currency='" + currency + '\'' +
                '}';
    }
}
