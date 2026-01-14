package com.voyageconnect.repository;

import com.voyageconnect.entity.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository Spring Data JPA pour l'entité Flight.
 * 
 * Fournit les opérations de base et des requêtes personnalisées
 * pour la gestion des vols aériens.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {

    /**
     * Recherche des vols par destination.
     * 
     * @param destination la destination
     * @return la liste des vols pour cette destination
     */
    List<Flight> findByDestination(Destination destination);

    /**
     * Recherche des vols par ID de destination.
     * 
     * @param destinationId l'ID de la destination
     * @return la liste des vols pour cette destination
     */
    List<Flight> findByDestinationId(Long destinationId);

    /**
     * Recherche des vols par compagnie aérienne.
     * 
     * @param airline la compagnie aérienne
     * @return la liste des vols de cette compagnie
     */
    List<Flight> findByAirline(String airline);

    /**
     * Recherche des vols par aéroport de départ.
     * 
     * @param departureAirport l'aéroport de départ
     * @return la liste des vols partant de cet aéroport
     */
    List<Flight> findByDepartureAirport(String departureAirport);

    /**
     * Recherche des vols par aéroport d'arrivée.
     * 
     * @param arrivalAirport l'aéroport d'arrivée
     * @return la liste des vols arrivant à cet aéroport
     */
    List<Flight> findByArrivalAirport(String arrivalAirport);

    /**
     * Recherche des vols dans une plage de prix.
     * 
     * @param minPrice prix minimum
     * @param maxPrice prix maximum
     * @return la liste des vols dans cette plage de prix
     */
    @Query("SELECT f FROM Flight f WHERE f.price BETWEEN :minPrice AND :maxPrice")
    List<Flight> findByPriceRange(@Param("minPrice") BigDecimal minPrice, 
                                  @Param("maxPrice") BigDecimal maxPrice);

    /**
     * Recherche des vols avec des places disponibles.
     * 
     * @return la liste des vols disponibles
     */
    @Query("SELECT f FROM Flight f WHERE f.availableSeats > 0")
    List<Flight> findAvailableFlights();

    /**
     * Recherche des vols par terme de recherche.
     * 
     * @param searchTerm le terme de recherche
     * @return la liste des vols correspondants
     */
    @Query("SELECT f FROM Flight f WHERE " +
           "LOWER(f.flightNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(f.airline) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(f.departureAirport) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(f.arrivalAirport) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Flight> findBySearchTerm(@Param("searchTerm") String searchTerm);

    /**
     * Recherche des vols par plage de dates de départ.
     * 
     * @param startDate date de début
     * @param endDate date de fin
     * @return la liste des vols dans cette période
     */
    @Query("SELECT f FROM Flight f WHERE f.departureTime BETWEEN :startDate AND :endDate")
    List<Flight> findByDepartureTimeBetween(@Param("startDate") LocalDateTime startDate, 
                                            @Param("endDate") LocalDateTime endDate);

    /**
     * Recherche des vols après une date spécifique.
     * 
     * @param date la date de référence
     * @return la liste des vols après cette date
     */
    List<Flight> findByDepartureTimeAfter(LocalDateTime date);

    /**
     * Recherche des vols avant une date spécifique.
     * 
     * @param date la date de référence
     * @return la liste des vols avant cette date
     */
    List<Flight> findByDepartureTimeBefore(LocalDateTime date);

    /**
     * Recherche des vols par numéro de vol.
     * 
     * @param flightNumber le numéro de vol
     * @return le vol trouvé ou Optional.empty()
     */
    Optional<Flight> findByFlightNumber(String flightNumber);

    /**
     * Recherche avancée de vols avec plusieurs critères.
     * 
     * @param destinationId ID de la destination (optionnel)
     * @param airline compagnie aérienne (optionnel)
     * @param minPrice prix minimum (optionnel)
     * @param maxPrice prix maximum (optionnel)
     * @param departureDate date de départ (optionnel)
     * @return la liste des vols correspondants
     */
    @Query("SELECT f FROM Flight f WHERE " +
           "(:destinationId IS NULL OR f.destination.id = :destinationId) AND " +
           "(:airline IS NULL OR f.airline = :airline) AND " +
           "(:minPrice IS NULL OR f.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR f.price <= :maxPrice) AND " +
           "(:departureDate IS NULL OR DATE(f.departureTime) = DATE(:departureDate)) AND " +
           "f.availableSeats > 0")
    List<Flight> findFlightsWithFilters(
            @Param("destinationId") Long destinationId,
            @Param("airline") String airline,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("departureDate") LocalDateTime departureDate);

    /**
     * Recherche des vols par route (aéroport de départ vers aéroport d'arrivée).
     * 
     * @param departureAirportCode code de l'aéroport de départ
     * @param arrivalAirportCode code de l'aéroport d'arrivée
     * @return la liste des vols sur cette route
     */
    @Query("SELECT f FROM Flight f WHERE f.departureAirportCode = :departureCode AND f.arrivalAirportCode = :arrivalCode")
    List<Flight> findByRoute(@Param("departureCode") String departureAirportCode, 
                            @Param("arrivalCode") String arrivalAirportCode);

    /**
     * Compte le nombre de vols par destination.
     * 
     * @param destinationId l'ID de la destination
     * @return le nombre de vols pour cette destination
     */
    @Query("SELECT COUNT(f) FROM Flight f WHERE f.destination.id = :destinationId")
    long countByDestinationId(@Param("destinationId") Long destinationId);

    /**
     * Recherche des vols directs vers une destination.
     * 
     * @param destinationId l'ID de la destination
     * @param departureAirportCode l'aéroport de départ
     * @return la liste des vols directs
     */
    @Query("SELECT f FROM Flight f WHERE f.destination.id = :destinationId AND f.departureAirportCode = :departureCode")
    List<Flight> findDirectFlightsToDestination(@Param("destinationId") Long destinationId, 
                                               @Param("departureCode") String departureAirportCode);

    /**
     * Recherche les vols les moins chers.
     * 
     * @param limit le nombre maximum de résultats
     * @return la liste des vols les moins chers
     */
    @Query("SELECT f FROM Flight f ORDER BY f.price ASC")
    List<Flight> findCheapestFlights();

    /**
     * Recherche des vols par type d'avion.
     * 
     * @param aircraftType le type d'avion
     * @return la liste des vols de ce type
     */
    List<Flight> findByAircraftType(String aircraftType);
}
