package com.voyageconnect.repository;

import com.voyageconnect.entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repository Spring Data JPA pour l'entité Hotel.
 * 
 * Fournit les opérations de base et des requêtes personnalisées
 * pour la gestion des hôtels.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {

    /**
     * Recherche des hôtels par destination.
     * 
     * @param destination la destination
     * @return la liste des hôtels pour cette destination
     */
    List<Hotel> findByDestination(Destination destination);

    /**
     * Recherche des hôtels par ID de destination.
     * 
     * @param destinationId l'ID de la destination
     * @return la liste des hôtels pour cette destination
     */
    List<Hotel> findByDestinationId(Long destinationId);

    /**
     * Recherche des hôtels par nombre d'étoiles.
     * 
     * @param stars le nombre d'étoiles
     * @return la liste des hôtels avec ce nombre d'étoiles
     */
    List<Hotel> findByStars(Integer stars);

    /**
     * Recherche des hôtels dans une plage de prix.
     * 
     * @param minPrice prix minimum
     * @param maxPrice prix maximum
     * @return la liste des hôtels dans cette plage de prix
     */
    @Query("SELECT h FROM Hotel h WHERE h.pricePerNight BETWEEN :minPrice AND :maxPrice")
    List<Hotel> findByPriceRange(@Param("minPrice") BigDecimal minPrice, 
                                @Param("maxPrice") BigDecimal maxPrice);

    /**
     * Recherche des hôtels avec des chambres disponibles.
     * 
     * @return la liste des hôtels disponibles
     */
    @Query("SELECT h FROM Hotel h WHERE h.availableRooms > 0")
    List<Hotel> findAvailableHotels();

    /**
     * Recherche des hôtels par terme de recherche.
     * 
     * @param searchTerm le terme de recherche
     * @return la liste des hôtels correspondants
     */
    @Query("SELECT h FROM Hotel h WHERE " +
           "LOWER(h.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(h.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(h.address) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Hotel> findBySearchTerm(@Param("searchTerm") String searchTerm);

    /**
     * Recherche des hôtels par note minimum.
     * 
     * @param minRating la note minimum
     * @return la liste des hôtels avec cette note ou plus
     */
    @Query("SELECT h FROM Hotel h WHERE h.rating >= :minRating")
    List<Hotel> findByMinRating(@Param("minRating") BigDecimal minRating);

    /**
     * Recherche des hôtels par nombre d'étoiles minimum.
     * 
     * @param minStars le nombre d'étoiles minimum
     * @return la liste des hôtels avec ce nombre d'étoiles ou plus
     */
    @Query("SELECT h FROM Hotel h WHERE h.stars >= :minStars")
    List<Hotel> findByMinStars(@Param("minStars") Integer minStars);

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
    @Query("SELECT h FROM Hotel h WHERE " +
           "(:destinationId IS NULL OR h.destination.id = :destinationId) AND " +
           "(:minPrice IS NULL OR h.pricePerNight >= :minPrice) AND " +
           "(:maxPrice IS NULL OR h.pricePerNight <= :maxPrice) AND " +
           "(:minStars IS NULL OR h.stars >= :minStars) AND " +
           "(:minRating IS NULL OR h.rating >= :minRating) AND " +
           "h.availableRooms > 0")
    List<Hotel> findHotelsWithFilters(
            @Param("destinationId") Long destinationId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("minStars") Integer minStars,
            @Param("minRating") BigDecimal minRating);

    /**
     * Recherche les hôtels les mieux notés.
     * 
     * @return la liste des hôtels les mieux notés
     */
    @Query("SELECT h FROM Hotel h WHERE h.rating IS NOT NULL ORDER BY h.rating DESC")
    List<Hotel> findTopRatedHotels();

    /**
     * Compte le nombre d'hôtels par destination.
     * 
     * @param destinationId l'ID de la destination
     * @return le nombre d'hôtels pour cette destination
     */
    @Query("SELECT COUNT(h) FROM Hotel h WHERE h.destination.id = :destinationId")
    long countByDestinationId(@Param("destinationId") Long destinationId);

    /**
     * Recherche des hôtels avec des équipements spécifiques.
     * 
     * @param amenity l'équipement recherché
     * @return la liste des hôtels ayant cet équipement
     */
    @Query("SELECT h FROM Hotel h WHERE LOWER(h.amenities) LIKE LOWER(CONCAT('%', :amenity, '%'))")
    List<Hotel> findByAmenity(@Param("amenity") String amenity);

    /**
     * Recherche des hôtels par plage de prix et destination.
     * 
     * @param destinationId l'ID de la destination
     * @param minPrice prix minimum
     * @param maxPrice prix maximum
     * @return la liste des hôtels correspondants
     */
    @Query("SELECT h FROM Hotel h WHERE h.destination.id = :destinationId AND " +
           "h.pricePerNight BETWEEN :minPrice AND :maxPrice AND h.availableRooms > 0")
    List<Hotel> findByDestinationAndPriceRange(
            @Param("destinationId") Long destinationId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice);
}
