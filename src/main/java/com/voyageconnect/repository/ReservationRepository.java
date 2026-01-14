package com.voyageconnect.repository;

import com.voyageconnect.entity.Reservation;
import com.voyageconnect.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository Spring Data JPA pour l'entité Reservation.
 * 
 * Fournit les opérations de base et des requêtes personnalisées
 * pour la gestion des réservations.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /**
     * Recherche des réservations par utilisateur.
     * 
     * @param user l'utilisateur
     * @return la liste des réservations de cet utilisateur
     */
    List<Reservation> findByUser(User user);

    /**
     * Recherche des réservations par ID d'utilisateur.
     * 
     * @param userId l'ID de l'utilisateur
     * @return la liste des réservations de cet utilisateur
     */
    List<Reservation> findByUserId(Long userId);

    /**
     * Recherche des réservations par statut.
     * 
     * @param status le statut de réservation
     * @return la liste des réservations avec ce statut
     */
    List<Reservation> findByStatus(Reservation.ReservationStatus status);

    /**
     * Recherche des réservations par numéro de réservation.
     * 
     * @param reservationNumber le numéro de réservation
     * @return la réservation trouvée ou Optional.empty()
     */
    Optional<Reservation> findByReservationNumber(String reservationNumber);

    /**
     * Recherche des réservations par voyage.
     * 
     * @param voyageId l'ID du voyage
     * @return la liste des réservations pour ce voyage
     */
    List<Reservation> findByVoyageId(Long voyageId);

    /**
     * Recherche des réservations par hôtel.
     * 
     * @param hotelId l'ID de l'hôtel
     * @return la liste des réservations pour cet hôtel
     */
    List<Reservation> findByHotelId(Long hotelId);

    /**
     * Recherche des réservations par vol.
     * 
     * @param flightId l'ID du vol
     * @return la liste des réservations pour ce vol
     */
    List<Reservation> findByFlightId(Long flightId);

    /**
     * Recherche des réservations par statut de paiement.
     * 
     * @param paymentStatus le statut de paiement
     * @return la liste des réservations avec ce statut de paiement
     */
    List<Reservation> findByPaymentStatus(String paymentStatus);

    /**
     * Recherche des réservations dans une plage de dates de réservation.
     * 
     * @param startDate date de début
     * @param endDate date de fin
     * @return la liste des réservations dans cette période
     */
    @Query("SELECT r FROM Reservation r WHERE r.bookingDate BETWEEN :startDate AND :endDate")
    List<Reservation> findByBookingDateBetween(@Param("startDate") LocalDateTime startDate, 
                                              @Param("endDate") LocalDateTime endDate);

    /**
     * Recherche des réservations par plage de prix.
     * 
     * @param minPrice prix minimum
     * @param maxPrice prix maximum
     * @return la liste des réservations dans cette plage de prix
     */
    @Query("SELECT r FROM Reservation r WHERE r.totalPrice BETWEEN :minPrice AND :maxPrice")
    List<Reservation> findByPriceRange(@Param("minPrice") BigDecimal minPrice, 
                                       @Param("maxPrice") BigDecimal maxPrice);

    /**
     * Compte le nombre de réservations par utilisateur.
     * 
     * @param userId l'ID de l'utilisateur
     * @return le nombre de réservations de cet utilisateur
     */
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);

    /**
     * Compte le nombre de réservations par statut.
     * 
     * @param status le statut
     * @return le nombre de réservations avec ce statut
     */
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.status = :status")
    long countByStatus(@Param("status") Reservation.ReservationStatus status);

    /**
     * Recherche les réservations récentes d'un utilisateur.
     * 
     * @param userId l'ID de l'utilisateur
     * @param limit le nombre maximum de résultats
     * @return la liste des réservations récentes
     */
    @Query("SELECT r FROM Reservation r WHERE r.user.id = :userId ORDER BY r.bookingDate DESC")
    List<Reservation> findRecentReservationsByUser(@Param("userId") Long userId);

    /**
     * Recherche des réservations par terme de recherche.
     * 
     * @param searchTerm le terme de recherche
     * @param userId l'ID de l'utilisateur (pour limiter à ses réservations)
     * @return la liste des réservations correspondantes
     */
    @Query("SELECT r FROM Reservation r WHERE " +
           "r.user.id = :userId AND " +
           "(LOWER(r.reservationNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(r.specialRequests) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<Reservation> findBySearchTermAndUser(@Param("searchTerm") String searchTerm, 
                                             @Param("userId") Long userId);

    /**
     * Recherche des réservations confirmées à venir.
     * 
     * @param userId l'ID de l'utilisateur
     * @return la liste des réservations confirmées futures
     */
    @Query("SELECT r FROM Reservation r WHERE r.user.id = :userId AND r.status = 'CONFIRMED' AND " +
           "EXISTS (SELECT v FROM Voyage v WHERE v.id = r.voyage.id AND v.startDate > CURRENT_TIMESTAMP)")
    List<Reservation> findUpcomingConfirmedReservations(@Param("userId") Long userId);

    /**
     * Calcule le chiffre d'affaires total par statut de paiement.
     * 
     * @param paymentStatus le statut de paiement
     * @return le chiffre d'affaires total
     */
    @Query("SELECT SUM(r.totalPrice) FROM Reservation r WHERE r.paymentStatus = :paymentStatus")
    BigDecimal sumTotalPriceByPaymentStatus(@Param("paymentStatus") String paymentStatus);

    /**
     * Recherche des réservations par méthode de paiement.
     * 
     * @param paymentMethod la méthode de paiement
     * @return la liste des réservations avec cette méthode
     */
    List<Reservation> findByPaymentMethod(String paymentMethod);

    /**
     * Recherche des réservations annulées avec motif.
     * 
     * @return la liste des réservations annulées avec motif
     */
    @Query("SELECT r FROM Reservation r WHERE r.status = 'CANCELLED' AND r.cancellationReason IS NOT NULL")
    List<Reservation> findCancelledWithReason();

    /**
     * Recherche des réservations qui nécessitent une confirmation.
     * 
     * @return la liste des réservations en attente de confirmation
     */
    @Query("SELECT r FROM Reservation r WHERE r.status = 'PENDING' AND r.paymentStatus = 'PAID'")
    List<Reservation> findPendingPaidReservations();
}
