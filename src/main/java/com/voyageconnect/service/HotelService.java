package com.voyageconnect.service;

import com.voyageconnect.entity.Hotel;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Interface de service pour la gestion des hôtels.
 * 
 * Fournit les opérations métier pour la création, recherche,
 * modification et gestion des hôtels.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
public interface HotelService {

    /**
     * Crée un nouvel hôtel.
     * 
     * @param hotel l'hôtel à créer
     * @return l'hôtel créé
     * @throws ResourceNotFoundException si la destination n'existe pas
     */
    Hotel createHotel(Hotel hotel);

    /**
     * Met à jour un hôtel existant.
     * 
     * @param id l'ID de l'hôtel
     * @param hotelDetails les nouvelles informations
     * @return l'hôtel mis à jour
     * @throws ResourceNotFoundException si l'hôtel n'existe pas
     * @throws OptimisticLockingException en cas de conflit de modification
     */
    Hotel updateHotel(Long id, Hotel hotelDetails);

    /**
     * Recherche un hôtel par son ID.
     * 
     * @param id l'ID de l'hôtel
     * @return l'hôtel trouvé ou Optional.empty()
     */
    Optional<Hotel> findHotelById(Long id);

    /**
     * Recherche des hôtels par destination.
     * 
     * @param destinationId l'ID de la destination
     * @return la liste des hôtels pour cette destination
     */
    List<Hotel> findHotelsByDestination(Long destinationId);

    /**
     * Recherche des hôtels dans une plage de prix.
     * 
     * @param minPrice prix minimum
     * @param maxPrice prix maximum
     * @return la liste des hôtels dans cette plage de prix
     */
    List<Hotel> findHotelsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * Recherche des hôtels par nombre d'étoiles.
     * 
     * @param stars le nombre d'étoiles
     * @return la liste des hôtels avec ce nombre d'étoiles
     */
    List<Hotel> findHotelsByStars(Integer stars);

    /**
     * Recherche des hôtels avec des chambres disponibles.
     * 
     * @return la liste des hôtels disponibles
     */
    List<Hotel> findAvailableHotels();

    /**
     * Recherche des hôtels par terme de recherche.
     * 
     * @param searchTerm le terme de recherche
     * @return la liste des hôtels correspondants
     */
    List<Hotel> searchHotels(String searchTerm);

    /**
     * Recherche avancée d'hôtels avec plusieurs critères.
     * 
     * @param destinationId ID de la destination (optionnel)
     * @param minPrice prix minimum (optionnel)
     * @param maxPrice prix maximum (optionnel)
     * @param minStars nombre d'étoiles minimum (optionnel)
     * @param minRating note minimum (optionnel)
     * @return la liste des hôtels correspondants
     */
    List<Hotel> searchHotelsWithFilters(Long destinationId, BigDecimal minPrice, BigDecimal maxPrice,
                                      Integer minStars, BigDecimal minRating);

    /**
     * Recherche les hôtels les mieux notés.
     * 
     * @return la liste des hôtels les mieux notés
     */
    List<Hotel> findTopRatedHotels();

    /**
     * Met à jour le nombre de chambres disponibles.
     * 
     * @param hotelId l'ID de l'hôtel
     * @param roomsChange le changement de chambres (positif ou négatif)
     * @return l'hôtel mis à jour
     * @throws ResourceNotFoundException si l'hôtel n'existe pas
     * @throws InsufficientAvailabilityException si pas assez de chambres
     */
    Hotel updateAvailableRooms(Long hotelId, int roomsChange);

    /**
     * Compte le nombre d'hôtels par destination.
     * 
     * @param destinationId l'ID de la destination
     * @return le nombre d'hôtels pour cette destination
     */
    long countHotelsByDestination(Long destinationId);

    /**
     * Supprime un hôtel.
     * 
     * @param id l'ID de l'hôtel à supprimer
     * @throws ResourceNotFoundException si l'hôtel n'existe pas
     * @throws BusinessRuleException si des réservations existent
     */
    void deleteHotel(Long id);
}
