package com.voyageconnect.repository;

import com.voyageconnect.entity.Destination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository Spring Data JPA pour l'entité Destination.
 * 
 * Fournit les opérations de base et des requêtes personnalisées
 * pour la gestion des destinations de voyage.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Repository
public interface DestinationRepository extends JpaRepository<Destination, Long> {

    /**
     * Recherche une destination par sa ville.
     * 
     * @param city la ville à rechercher
     * @return la destination trouvée ou Optional.empty()
     */
    Optional<Destination> findByCity(String city);

    /**
     * Recherche des destinations par pays.
     * 
     * @param country le pays à rechercher
     * @return la liste des destinations du pays
     */
    List<Destination> findByCountry(String country);

    /**
     * Recherche des destinations par ville et pays.
     * 
     * @param city la ville
     * @param country le pays
     * @return la destination trouvée ou Optional.empty()
     */
    Optional<Destination> findByCityAndCountry(String city, String country);

    /**
     * Recherche des destinations dont le nom contient le texte spécifié.
     * 
     * @param searchTerm le terme de recherche
     * @return la liste des destinations correspondantes
     */
    @Query("SELECT d FROM Destination d WHERE " +
           "LOWER(d.city) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(d.country) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(d.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Destination> findBySearchTerm(@Param("searchTerm") String searchTerm);

    /**
     * Recherche les destinations les plus populaires (avec le plus de voyages).
     * 
     * @param limit le nombre maximum de résultats
     * @return la liste des destinations populaires
     */
    @Query("SELECT d FROM Destination d LEFT JOIN d.voyages v " +
           "GROUP BY d.id ORDER BY COUNT(v.id) DESC")
    List<Destination> findPopularDestinations();

    /**
     * Compte le nombre de destinations par pays.
     * 
     * @param country le pays
     * @return le nombre de destinations dans ce pays
     */
    @Query("SELECT COUNT(d) FROM Destination d WHERE d.country = :country")
    long countByCountry(@Param("country") String country);

    /**
     * Recherche toutes les destinations triées par ville puis pays.
     * 
     * @return la liste des destinations triées
     */
    @Query("SELECT d FROM Destination d ORDER BY d.city, d.country")
    List<Destination> findAllOrderByCityCountry();

    /**
     * Recherche des destinations avec des voyages actifs.
     * 
     * @return la liste des destinations ayant des voyages actifs
     */
    @Query("SELECT DISTINCT d FROM Destination d JOIN d.voyages v WHERE v.isActive = true")
    List<Destination> findDestinationsWithActiveVoyages();
}
