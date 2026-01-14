package com.voyageconnect.service;

import com.voyageconnect.entity.Flight;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Interface de service pour la gestion des vols.
 * 
 * Fournit les opérations métier pour la création, recherche,
 * modification et gestion des vols aériens.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
public interface FlightService {

    /**
     * Crée un nouveau vol.
     * 
     * @param flight le vol à créer
     * @return le vol créé
     * @throws ResourceNotFoundException si la destination n'existe pas
     */
    Flight createFlight(Flight flight);

    /**
     * Met à jour un vol existant.
     * 
     * @param id l'ID du vol
     * @param flightDetails les nouvelles informations
     * @return le vol mis à jour
     * @throws ResourceNotFoundException si le vol n'existe pas
     * @throws OptimisticLockingException en cas de conflit de modification
     */
    Flight updateFlight(Long id, Flight flightDetails);

    /**
     * Recherche un vol par son ID.
     * 
     * @param id l'ID du vol
     * @return le vol trouvé ou Optional.empty()
     */
    Optional<Flight> findFlightById(Long id);

    /**
     * Recherche des vols par destination.
     * 
     * @param destinationId l'ID de la destination
     * @return la liste des vols pour cette destination
     */
    List<Flight> findFlightsByDestination(Long destinationId);

    /**
     * Recherche des vols par compagnie aérienne.
     * 
     * @param airline la compagnie aérienne
     * @return la liste des vols de cette compagnie
     */
    List<Flight> findFlightsByAirline(String airline);

    /**
     * Recherche des vols dans une plage de prix.
     * 
     * @param minPrice prix minimum
     * @param maxPrice prix maximum
     * @return la liste des vols dans cette plage de prix
     */
    List<Flight> findFlightsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * Recherche des vols avec des sièges disponibles.
     * 
     * @return la liste des vols disponibles
     */
    List<Flight> findAvailableFlights();

    /**
     * Recherche des vols par terme de recherche.
     * 
     * @param searchTerm le terme de recherche
     * @return la liste des vols correspondants
     */
    List<Flight> searchFlights(String searchTerm);

    /**
     * Recherche des vols par plage de dates de départ.
     * 
     * @param startDate date de début
     * @param endDate date de fin
     * @return la liste des vols dans cette période
     */
    List<Flight> findFlightsByDepartureDateRange(LocalDateTime startDate, LocalDateTime endDate);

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
    List<Flight> searchFlightsWithFilters(Long destinationId, String airline,
                                         BigDecimal minPrice, BigDecimal maxPrice,
                                         LocalDateTime departureDate);

    /**
     * Recherche des vols par route (aéroport de départ vers aéroport d'arrivée).
     * 
     * @param departureAirportCode code de l'aéroport de départ
     * @param arrivalAirportCode code de l'aéroport d'arrivée
     * @return la liste des vols sur cette route
     */
    List<Flight> findFlightsByRoute(String departureAirportCode, String arrivalAirportCode);

    /**
     * Recherche les vols les moins chers.
     * 
     * @return la liste des vols les moins chers
     */
    List<Flight> findCheapestFlights();

    /**
     * Met à jour le nombre de sièges disponibles.
     * 
     * @param flightId l'ID du vol
     * @param seatsChange le changement de sièges (positif ou négatif)
     * @return le vol mis à jour
     * @throws ResourceNotFoundException si le vol n'existe pas
     * @throws InsufficientAvailabilityException si pas assez de sièges
     */
    Flight updateAvailableSeats(Long flightId, int seatsChange);

    /**
     * Compte le nombre de vols par destination.
     * 
     * @param destinationId l'ID de la destination
     * @return le nombre de vols pour cette destination
     */
    long countFlightsByDestination(Long destinationId);

    /**
     * Supprime un vol.
     * 
     * @param id l'ID du vol à supprimer
     * @throws ResourceNotFoundException si le vol n'existe pas
     * @throws BusinessRuleException si des réservations existent
     */
    void deleteFlight(Long id);
}
