package com.voyageconnect.repository;

import com.voyageconnect.entity.Review;
import com.voyageconnect.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Repository Spring Data JPA pour l'entité Review.
 * 
 * Fournit les opérations de base et des requêtes personnalisées
 * pour la gestion des avis/évaluations.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    /**
     * Recherche des avis par utilisateur.
     * 
     * @param user l'utilisateur
     * @return la liste des avis de cet utilisateur
     */
    List<Review> findByUser(User user);

    /**
     * Recherche des avis par ID d'utilisateur.
     * 
     * @param userId l'ID de l'utilisateur
     * @return la liste des avis de cet utilisateur
     */
    List<Review> findByUserId(Long userId);

    /**
     * Recherche des avis par voyage.
     * 
     * @param voyageId l'ID du voyage
     * @return la liste des avis pour ce voyage
     */
    List<Review> findByVoyageId(Long voyageId);

    /**
     * Recherche des avis par hôtel.
     * 
     * @param hotelId l'ID de l'hôtel
     * @return la liste des avis pour cet hôtel
     */
    List<Review> findByHotelId(Long hotelId);

    /**
     * Recherche des avis par vol.
     * 
     * @param flightId l'ID du vol
     * @return la liste des avis pour ce vol
     */
    List<Review> findByFlightId(Long flightId);

    /**
     * Recherche des avis par réservation.
     * 
     * @param reservationId l'ID de la réservation
     * @return la liste des avis pour cette réservation
     */
    List<Review> findByReservationId(Long reservationId);

    /**
     * Recherche des avis vérifiés.
     * 
     * @return la liste des avis vérifiés
     */
    List<Review> findByIsVerifiedTrue();

    /**
     * Recherche des avis par note minimum.
     * 
     * @param minRating la note minimum
     * @return la liste des avis avec cette note ou plus
     */
    @Query("SELECT r FROM Review r WHERE r.rating >= :minRating")
    List<Review> findByMinRating(@Param("minRating") BigDecimal minRating);

    /**
     * Recherche des avis par note maximum.
     * 
     * @param maxRating la note maximum
     * @return la liste des avis avec cette note ou moins
     */
    @Query("SELECT r FROM Review r WHERE r.rating <= :maxRating")
    List<Review> findByMaxRating(@Param("maxRating") BigDecimal maxRating);

    /**
     * Recherche des avis dans une plage de notes.
     * 
     * @param minRating note minimum
     * @param maxRating note maximum
     * @return la liste des avis dans cette plage de notes
     */
    @Query("SELECT r FROM Review r WHERE r.rating BETWEEN :minRating AND :maxRating")
    List<Review> findByRatingRange(@Param("minRating") BigDecimal minRating, 
                                   @Param("maxRating") BigDecimal maxRating);

    /**
     * Compte le nombre d'avis par utilisateur.
     * 
     * @param userId l'ID de l'utilisateur
     * @return le nombre d'avis de cet utilisateur
     */
    @Query("SELECT COUNT(r) FROM Review r WHERE r.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);

    /**
     * Compte le nombre d'avis par voyage.
     * 
     * @param voyageId l'ID du voyage
     * @return le nombre d'avis pour ce voyage
     */
    @Query("SELECT COUNT(r) FROM Review r WHERE r.voyage.id = :voyageId")
    long countByVoyageId(@Param("voyageId") Long voyageId);

    /**
     * Compte le nombre d'avis par hôtel.
     * 
     * @param hotelId l'ID de l'hôtel
     * @return le nombre d'avis pour cet hôtel
     */
    @Query("SELECT COUNT(r) FROM Review r WHERE r.hotel.id = :hotelId")
    long countByHotelId(@Param("hotelId") Long hotelId);

    /**
     * Compte le nombre d'avis par vol.
     * 
     * @param flightId l'ID du vol
     * @return le nombre d'avis pour ce vol
     */
    @Query("SELECT COUNT(r) FROM Review r WHERE r.flight.id = :flightId")
    long countByFlightId(@Param("flightId") Long flightId);

    /**
     * Calcule la note moyenne pour un voyage.
     * 
     * @param voyageId l'ID du voyage
     * @return la note moyenne
     */
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.voyage.id = :voyageId")
    BigDecimal findAverageRatingByVoyageId(@Param("voyageId") Long voyageId);

    /**
     * Calcule la note moyenne pour un hôtel.
     * 
     * @param hotelId l'ID de l'hôtel
     * @return la note moyenne
     */
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.hotel.id = :hotelId")
    BigDecimal findAverageRatingByHotelId(@Param("hotelId") Long hotelId);

    /**
     * Calcule la note moyenne pour un vol.
     * 
     * @param flightId l'ID du vol
     * @return la note moyenne
     */
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.flight.id = :flightId")
    BigDecimal findAverageRatingByFlightId(@Param("flightId") Long flightId);

    /**
     * Recherche les avis les plus utiles (plus de votes "utile").
     * 
     * @return la liste des avis les plus utiles
     */
    @Query("SELECT r FROM Review r WHERE r.helpfulCount > 0 ORDER BY r.helpfulCount DESC")
    List<Review> findMostHelpfulReviews();

    /**
     * Recherche des avis contenant un terme spécifique.
     * 
     * @param searchTerm le terme de recherche
     * @return la liste des avis contenant ce terme
     */
    @Query("SELECT r FROM Review r WHERE LOWER(r.comment) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Review> findByCommentContaining(@Param("searchTerm") String searchTerm);

    /**
     * Recherche les avis récents.
     * 
     * @return la liste des avis les plus récents
     */
    @Query("SELECT r FROM Review r ORDER BY r.createdAt DESC")
    List<Review> findRecentReviews();

    /**
     * Vérifie si un utilisateur a déjà laissé un avis pour une réservation.
     * 
     * @param userId l'ID de l'utilisateur
     * @param reservationId l'ID de la réservation
     * @return true si un avis existe, false sinon
     */
    @Query("SELECT COUNT(r) > 0 FROM Review r WHERE r.user.id = :userId AND r.reservation.id = :reservationId")
    boolean existsByUserIdAndReservationId(@Param("userId") Long userId, 
                                          @Param("reservationId") Long reservationId);

    /**
     * Recherche des avis par type de service et note.
     * 
     * @param serviceType le type de service (VOYAGE, HOTEL, FLIGHT)
     * @param rating la note
     * @return la liste des avis correspondants
     */
    @Query("SELECT r FROM Review r WHERE " +
           "(:serviceType = 'VOYAGE' AND r.voyage IS NOT NULL) OR " +
           "(:serviceType = 'HOTEL' AND r.hotel IS NOT NULL) OR " +
           "(:serviceType = 'FLIGHT' AND r.flight IS NOT NULL) AND " +
           "r.rating = :rating")
    List<Review> findByServiceTypeAndRating(@Param("serviceType") String serviceType, 
                                           @Param("rating") BigDecimal rating);

    /**
     * Recherche les avis avec les meilleures notes.
     * 
     * @return la liste des avis avec 5 étoiles
     */
    @Query("SELECT r FROM Review r WHERE r.rating = 5.0 ORDER BY r.createdAt DESC")
    List<Review> findFiveStarReviews();

    /**
     * Recherche les avis avec les moins bonnes notes.
     * 
     * @return la liste des avis avec 1 ou 2 étoiles
     */
    @Query("SELECT r FROM Review r WHERE r.rating <= 2.0 ORDER BY r.createdAt DESC")
    List<Review> findLowRatedReviews();
}
