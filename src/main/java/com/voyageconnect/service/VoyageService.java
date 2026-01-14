package com.voyageconnect.service;

import com.voyageconnect.entity.Voyage;
import com.voyageconnect.entity.Destination;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Interface de service pour la gestion des voyages.
 * 
 * Fournit les opérations métier pour la création, recherche,
 * modification et gestion des voyages/packages.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
public interface VoyageService {

    /**
     * Crée un nouveau voyage.
     * 
     * @param voyage le voyage à créer
     * @return le voyage créé
     * @throws ResourceNotFoundException si la destination n'existe pas
     */
    Voyage createVoyage(Voyage voyage);

    /**
     * Met à jour un voyage existant.
     * 
     * @param id l'ID du voyage
     * @param voyageDetails les nouvelles informations
     * @return le voyage mis à jour
     * @throws ResourceNotFoundException si le voyage n'existe pas
     * @throws OptimisticLockingException en cas de conflit de modification
     */
    Voyage updateVoyage(Long id, Voyage voyageDetails);

    /**
     * Recherche un voyage par son ID.
     * 
     * @param id l'ID du voyage
     * @return le voyage trouvé ou Optional.empty()
     */
    Optional<Voyage> findVoyageById(Long id);

    /**
     * Retourne tous les voyages actifs.
     * 
     * @return la liste des voyages actifs
     */
    List<Voyage> findAllActiveVoyages();

    /**
     * Retourne tous les voyages.
     * 
     * @return la liste de tous les voyages
     */
    List<Voyage> findAllVoyages();

    /**
     * Supprime un voyage.
     * 
     * @param id l'ID du voyage à supprimer
     * @throws ResourceNotFoundException si le voyage n'existe pas
     * @throws BusinessRuleException si des réservations existent
     */
    void deleteVoyage(Long id);

    /**
     * Active ou désactive un voyage.
     * 
     * @param id l'ID du voyage
     * @param active true pour activer, false pour désactiver
     * @return le voyage mis à jour
     * @throws ResourceNotFoundException si le voyage n'existe pas
     */
    Voyage toggleVoyageStatus(Long id, boolean active);

    /**
     * Marque ou démarque un voyage comme vedette.
     * 
     * @param id l'ID du voyage
     * @param featured true pour marquer comme vedette, false sinon
     * @return le voyage mis à jour
     * @throws ResourceNotFoundException si le voyage n'existe pas
     */
    Voyage toggleVoyageFeatured(Long id, boolean featured);

    /**
     * Recherche des voyages par destination.
     * 
     * @param destinationId l'ID de la destination
     * @return la liste des voyages pour cette destination
     */
    List<Voyage> findVoyagesByDestination(Long destinationId);

    /**
     * Recherche des voyages dans une plage de prix.
     * 
     * @param minPrice prix minimum
     * @param maxPrice prix maximum
     * @return la liste des voyages dans cette plage de prix
     */
    List<Voyage> findVoyagesByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * Recherche des voyages par terme de recherche.
     * 
     * @param searchTerm le terme de recherche
     * @return la liste des voyages correspondants
     */
    List<Voyage> searchVoyages(String searchTerm);

    /**
     * Recherche avancée de voyages avec plusieurs critères.
     * 
     * @param destinationId ID de la destination (optionnel)
     * @param minPrice prix minimum (optionnel)
     * @param maxPrice prix maximum (optionnel)
     * @param difficultyLevel niveau de difficulté (optionnel)
     * @param minDuration durée minimum (optionnel)
     * @param maxDuration durée maximum (optionnel)
     * @return la liste des voyages correspondants
     */
    List<Voyage> searchVoyagesWithFilters(Long destinationId, BigDecimal minPrice, BigDecimal maxPrice,
                                         String difficultyLevel, Integer minDuration, Integer maxDuration);

    /**
     * Recherche les voyages à venir.
     * 
     * @param fromDate date de début
     * @param toDate date de fin
     * @return la liste des voyages dans cette période
     */
    List<Voyage> findUpcomingVoyages(LocalDateTime fromDate, LocalDateTime toDate);

    /**
     * Recherche les voyages en vedette.
     * 
     * @return la liste des voyages en vedette
     */
    List<Voyage> findFeaturedVoyages();

    /**
     * Recherche les voyages avec promotions.
     * 
     * @return la liste des voyages en promotion
     */
    List<Voyage> findVoyagesWithDiscount();

    /**
     * Met à jour les places disponibles pour un voyage.
     * 
     * @param voyageId l'ID du voyage
     * @param placesChange le changement de places (positif ou négatif)
     * @return le voyage mis à jour
     * @throws ResourceNotFoundException si le voyage n'existe pas
     * @throws InsufficientAvailabilityException si pas assez de places disponibles
     * @throws OptimisticLockingException en cas de conflit de modification
     */
    Voyage updateAvailablePlaces(Long voyageId, int placesChange);

    /**
     * Vérifie la disponibilité d'un voyage.
     * 
     * @param voyageId l'ID du voyage
     * @param numberOfParticipants le nombre de participants souhaité
     * @return true si disponible, false sinon
     * @throws ResourceNotFoundException si le voyage n'existe pas
     */
    boolean checkAvailability(Long voyageId, int numberOfParticipants);

    /**
     * Ajoute un hôtel à un voyage.
     * 
     * @param voyageId l'ID du voyage
     * @param hotelId l'ID de l'hôtel
     * @return le voyage mis à jour
     * @throws ResourceNotFoundException si le voyage ou l'hôtel n'existe pas
     */
    Voyage addHotelToVoyage(Long voyageId, Long hotelId);

    /**
     * Retire un hôtel d'un voyage.
     * 
     * @param voyageId l'ID du voyage
     * @param hotelId l'ID de l'hôtel
     * @return le voyage mis à jour
     * @throws ResourceNotFoundException si le voyage ou l'hôtel n'existe pas
     */
    Voyage removeHotelFromVoyage(Long voyageId, Long hotelId);

    /**
     * Ajoute un vol à un voyage.
     * 
     * @param voyageId l'ID du voyage
     * @param flightId l'ID du vol
     * @return le voyage mis à jour
     * @throws ResourceNotFoundException si le voyage ou le vol n'existe pas
     */
    Voyage addFlightToVoyage(Long voyageId, Long flightId);

    /**
     * Retire un vol d'un voyage.
     * 
     * @param voyageId l'ID du voyage
     * @param flightId l'ID du vol
     * @return le voyage mis à jour
     * @throws ResourceNotFoundException si le voyage ou le vol n'existe pas
     */
    Voyage removeFlightFromVoyage(Long voyageId, Long flightId);

    /**
     * Calcule le prix total d'un voyage avec options.
     * 
     * @param voyageId l'ID du voyage
     * @param numberOfParticipants le nombre de participants
     * @param options les options supplémentaires
     * @return le prix total calculé
     * @throws ResourceNotFoundException si le voyage n'existe pas
     */
    BigDecimal calculateTotalPrice(Long voyageId, int numberOfParticipants, List<String> options);

    /**
     * Compte le nombre de voyages par destination.
     * 
     * @param destinationId l'ID de la destination
     * @return le nombre de voyages pour cette destination
     */
    long countVoyagesByDestination(Long destinationId);
}
