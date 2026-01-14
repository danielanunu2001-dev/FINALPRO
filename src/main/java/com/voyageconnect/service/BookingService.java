package com.voyageconnect.service;

import com.voyageconnect.entity.Reservation;
import com.voyageconnect.entity.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Interface de service pour la gestion des réservations.
 * 
 * Fournit les opérations métier pour la création, modification,
 * confirmation et annulation des réservations.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
public interface BookingService {

    /**
     * Crée une nouvelle réservation.
     * 
     * @param reservation la réservation à créer
     * @return la réservation créée
     * @throws ResourceNotFoundException si l'utilisateur ou le service n'existe pas
     * @throws InsufficientAvailabilityException si pas assez de places disponibles
     * @throws BusinessRuleException si les règles métier ne sont pas respectées
     */
    Reservation createReservation(Reservation reservation);

    /**
     * Crée une réservation de voyage.
     * 
     * @param userId l'ID de l'utilisateur
     * @param voyageId l'ID du voyage
     * @param numberOfParticipants le nombre de participants
     * @param specialRequests les demandes spéciales
     * @return la réservation créée
     * @throws ResourceNotFoundException si l'utilisateur ou le voyage n'existe pas
     * @throws InsufficientAvailabilityException si pas assez de places disponibles
     * @throws BusinessRuleException si les règles métier ne sont pas respectées
     */
    Reservation createVoyageReservation(Long userId, Long voyageId, int numberOfParticipants, String specialRequests);

    /**
     * Crée une réservation d'hôtel.
     * 
     * @param userId l'ID de l'utilisateur
     * @param hotelId l'ID de l'hôtel
     * @param numberOfRooms le nombre de chambres
     * @param checkInDate date d'arrivée
     * @param checkOutDate date de départ
     * @param specialRequests les demandes spéciales
     * @return la réservation créée
     * @throws ResourceNotFoundException si l'utilisateur ou l'hôtel n'existe pas
     * @throws InsufficientAvailabilityException si pas assez de chambres disponibles
     * @throws BusinessRuleException si les règles métier ne sont pas respectées
     */
    Reservation createHotelReservation(Long userId, Long hotelId, int numberOfRooms, 
                                    LocalDateTime checkInDate, LocalDateTime checkOutDate, 
                                    String specialRequests);

    /**
     * Crée une réservation de vol.
     * 
     * @param userId l'ID de l'utilisateur
     * @param flightId l'ID du vol
     * @param numberOfSeats le nombre de sièges
     * @param specialRequests les demandes spéciales
     * @return la réservation créée
     * @throws ResourceNotFoundException si l'utilisateur ou le vol n'existe pas
     * @throws InsufficientAvailabilityException si pas assez de sièges disponibles
     * @throws BusinessRuleException si les règles métier ne sont pas respectées
     */
    Reservation createFlightReservation(Long userId, Long flightId, int numberOfSeats, String specialRequests);

    /**
     * Met à jour une réservation existante.
     * 
     * @param id l'ID de la réservation
     * @param reservationDetails les nouvelles informations
     * @return la réservation mise à jour
     * @throws ResourceNotFoundException si la réservation n'existe pas
     * @throws OptimisticLockingException en cas de conflit de modification
     * @throws BusinessRuleException si la modification n'est pas autorisée
     */
    Reservation updateReservation(Long id, Reservation reservationDetails);

    /**
     * Recherche une réservation par son ID.
     * 
     * @param id l'ID de la réservation
     * @return la réservation trouvée ou Optional.empty()
     */
    Optional<Reservation> findReservationById(Long id);

    /**
     * Recherche une réservation par son numéro.
     * 
     * @param reservationNumber le numéro de réservation
     * @return la réservation trouvée ou Optional.empty()
     */
    Optional<Reservation> findReservationByNumber(String reservationNumber);

    /**
     * Retourne toutes les réservations d'un utilisateur.
     * 
     * @param userId l'ID de l'utilisateur
     * @return la liste des réservations de l'utilisateur
     */
    List<Reservation> findReservationsByUser(Long userId);

    /**
     * Retourne toutes les réservations.
     * 
     * @return la liste de toutes les réservations
     */
    List<Reservation> findAllReservations();

    /**
     * Confirme une réservation.
     * 
     * @param id l'ID de la réservation
     * @return la réservation confirmée
     * @throws ResourceNotFoundException si la réservation n'existe pas
     * @throws BusinessRuleException si la réservation ne peut pas être confirmée
     */
    Reservation confirmReservation(Long id);

    /**
     * Annule une réservation.
     * 
     * @param id l'ID de la réservation
     * @param reason le motif d'annulation
     * @return la réservation annulée
     * @throws ResourceNotFoundException si la réservation n'existe pas
     * @throws BusinessRuleException si la réservation ne peut pas être annulée
     */
    Reservation cancelReservation(Long id, String reason);

    /**
     * Met à jour le statut de paiement d'une réservation.
     * 
     * @param id l'ID de la réservation
     * @param paymentStatus le nouveau statut de paiement
     * @param paymentId l'ID de la transaction (optionnel)
     * @param paymentMethod la méthode de paiement (optionnel)
     * @return la réservation mise à jour
     * @throws ResourceNotFoundException si la réservation n'existe pas
     */
    Reservation updatePaymentStatus(Long id, String paymentStatus, String paymentId, String paymentMethod);

    /**
     * Recherche des réservations par statut.
     * 
     * @param status le statut de réservation
     * @return la liste des réservations avec ce statut
     */
    List<Reservation> findReservationsByStatus(Reservation.ReservationStatus status);

    /**
     * Recherche des réservations par statut de paiement.
     * 
     * @param paymentStatus le statut de paiement
     * @return la liste des réservations avec ce statut de paiement
     */
    List<Reservation> findReservationsByPaymentStatus(String paymentStatus);

    /**
     * Recherche les réservations à venir d'un utilisateur.
     * 
     * @param userId l'ID de l'utilisateur
     * @return la liste des réservations futures confirmées
     */
    List<Reservation> findUpcomingReservations(Long userId);

    /**
     * Recherche les réservations récentes.
     * 
     * @param limit le nombre maximum de résultats
     * @return la liste des réservations récentes
     */
    List<Reservation> findRecentReservations(int limit);

    /**
     * Recherche des réservations par terme de recherche.
     * 
     * @param searchTerm le terme de recherche
     * @param userId l'ID de l'utilisateur (pour limiter à ses réservations)
     * @return la liste des réservations correspondantes
     */
    List<Reservation> searchReservations(String searchTerm, Long userId);

    /**
     * Calcule le prix total d'une réservation.
     * 
     * @param reservation la réservation
     * @return le prix total calculé
     */
    BigDecimal calculateReservationPrice(Reservation reservation);

    /**
     * Vérifie si une réservation peut être modifiée.
     * 
     * @param reservationId l'ID de la réservation
     * @return true si modifiable, false sinon
     * @throws ResourceNotFoundException si la réservation n'existe pas
     */
    boolean isReservationModifiable(Long reservationId);

    /**
     * Vérifie si une réservation peut être annulée.
     * 
     * @param reservationId l'ID de la réservation
     * @return true si annulable, false sinon
     * @throws ResourceNotFoundException si la réservation n'existe pas
     */
    boolean isReservationCancellable(Long reservationId);

    /**
     * Calcule les frais d'annulation.
     * 
     * @param reservationId l'ID de la réservation
     * @return les frais d'annulation
     * @throws ResourceNotFoundException si la réservation n'existe pas
     */
    BigDecimal calculateCancellationFees(Long reservationId);

    /**
     * Compte le nombre de réservations par utilisateur.
     * 
     * @param userId l'ID de l'utilisateur
     * @return le nombre de réservations
     */
    long countReservationsByUser(Long userId);

    /**
     * Calcule le chiffre d'affaires total pour une période.
     * 
     * @param startDate date de début
     * @param endDate date de fin
     * @return le chiffre d'affaires total
     */
    BigDecimal calculateRevenue(LocalDateTime startDate, LocalDateTime endDate);
}
