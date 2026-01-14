package com.voyageconnect.repository;

import com.voyageconnect.entity.Voyage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository Spring Data JPA pour l'entité Voyage.
 * 
 * Fournit les opérations de base et des requêtes personnalisées
 * pour la gestion des voyages/packages.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Repository
public interface VoyageRepository extends JpaRepository<Voyage, Long> {

    /**
     * Recherche des voyages par destination.
     * 
     * @param destination la destination
     * @return la liste des voyages pour cette destination
     */
    List<Voyage> findByDestination(Destination destination);

    /**
     * Recherche des voyages par ID de destination.
     * 
     * @param destinationId l'ID de la destination
     * @return la liste des voyages pour cette destination
     */
    List<Voyage> findByDestinationId(Long destinationId);

    /**
     * Recherche des voyages actifs.
     * 
     * @return la liste des voyages actifs
     */
    List<Voyage> findByIsActiveTrue();

    /**
     * Recherche des voyages en vedette.
     * 
     * @return la liste des voyages en vedette
     */
    List<Voyage> findByIsFeaturedTrue();

    /**
     * Recherche des voyages actifs et en vedette.
     * 
     * @return la liste des voyages actifs et en vedette
     */
    @Query("SELECT v FROM Voyage v WHERE v.isActive = true AND v.isFeatured = true")
    List<Voyage> findActiveAndFeatured();

    /**
     * Recherche des voyages dont la date de début est après la date spécifiée.
     * 
     * @param date la date de référence
     * @return la liste des voyages à venir
     */
    List<Voyage> findByStartDateAfter(LocalDateTime date);

    /**
     * Recherche des voyages dans une plage de prix.
     * 
     * @param minPrice prix minimum
     * @param maxPrice prix maximum
     * @return la liste des voyages dans cette plage de prix
     */
    @Query("SELECT v FROM Voyage v WHERE v.price BETWEEN :minPrice AND :maxPrice")
    List<Voyage> findByPriceRange(@Param("minPrice") BigDecimal minPrice, 
                                 @Param("maxPrice") BigDecimal maxPrice);

    /**
     * Recherche des voyages par niveau de difficulté.
     * 
     * @param difficultyLevel le niveau de difficulté
     * @return la liste des voyages avec ce niveau
     */
    List<Voyage> findByDifficultyLevel(String difficultyLevel);

    /**
     * Recherche des voyages par durée.
     * 
     * @param durationDays la durée en jours
     * @return la liste des voyages de cette durée
     */
    List<Voyage> findByDurationDays(Integer durationDays);

    /**
     * Recherche des voyages avec des places disponibles.
     * 
     * @return la liste des voyages disponibles
     */
    @Query("SELECT v FROM Voyage v WHERE v.isActive = true AND " +
           "(v.availablePlaces IS NULL OR v.availablePlaces > 0)")
    List<Voyage> findAvailableVoyages();

    /**
     * Recherche des voyages par terme de recherche.
     * 
     * @param searchTerm le terme de recherche
     * @return la liste des voyages correspondants
     */
    @Query("SELECT v FROM Voyage v WHERE " +
           "LOWER(v.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(v.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(v.destination.city) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(v.destination.country) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Voyage> findBySearchTerm(@Param("searchTerm") String searchTerm);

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
    @Query("SELECT v FROM Voyage v WHERE " +
           "v.isActive = true AND " +
           "(:destinationId IS NULL OR v.destination.id = :destinationId) AND " +
           "(:minPrice IS NULL OR v.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR v.price <= :maxPrice) AND " +
           "(:difficultyLevel IS NULL OR v.difficultyLevel = :difficultyLevel) AND " +
           "(:minDuration IS NULL OR v.durationDays >= :minDuration) AND " +
           "(:maxDuration IS NULL OR v.durationDays <= :maxDuration) AND " +
           "(v.availablePlaces IS NULL OR v.availablePlaces > 0)")
    List<Voyage> findVoyagesWithFilters(
            @Param("destinationId") Long destinationId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("difficultyLevel") String difficultyLevel,
            @Param("minDuration") Integer minDuration,
            @Param("maxDuration") Integer maxDuration);

    /**
     * Recherche les voyages les mieux notés.
     * 
     * @param limit le nombre maximum de résultats
     * @return la liste des voyages les mieux notés
     */
    @Query("SELECT v FROM Voyage v WHERE v.rating IS NOT NULL ORDER BY v.rating DESC")
    List<Voyage> findTopRatedVoyages();

    /**
     * Recherche les voyages avec promotions.
     * 
     * @return la liste des voyages en promotion
     */
    @Query("SELECT v FROM Voyage v WHERE v.originalPrice IS NOT NULL AND v.originalPrice > v.price")
    List<Voyage> findVoyagesWithDiscount();

    /**
     * Compte le nombre de voyages par destination.
     * 
     * @param destinationId l'ID de la destination
     * @return le nombre de voyages pour cette destination
     */
    @Query("SELECT COUNT(v) FROM Voyage v WHERE v.destination.id = :destinationId")
    long countByDestinationId(@Param("destinationId") Long destinationId);

    /**
     * Recherche les voyages à venir dans les prochains jours.
     * 
     * @param fromDate date de début
     * @param toDate date de fin
     * @return la liste des voyages dans cette période
     */
    @Query("SELECT v FROM Voyage v WHERE v.startDate BETWEEN :fromDate AND :toDate AND v.isActive = true")
    List<Voyage> findUpcomingVoyages(@Param("fromDate") LocalDateTime fromDate, 
                                     @Param("toDate") LocalDateTime toDate);
}
