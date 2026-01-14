package com.voyageconnect.service;

import com.voyageconnect.entity.Reservation;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Interface de service pour la gestion des paiements.
 * 
 * Fournit les opérations métier pour le traitement des paiements,
 * la communication avec les fournisseurs de paiement et la gestion
 * des webhooks de paiement.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
public interface PaymentService {

    /**
     * Crée une intention de paiement.
     * 
     * @param reservationId l'ID de la réservation
     * @param amount le montant à payer
     * @param currency la devise
     * @return les détails de l'intention de paiement
     * @throws ResourceNotFoundException si la réservation n'existe pas
     * @throws PaymentException en cas d'erreur de paiement
     */
    Map<String, Object> createPaymentIntent(Long reservationId, BigDecimal amount, String currency);

    /**
     * Confirme un paiement.
     * 
     * @param paymentIntentId l'ID de l'intention de paiement
     * @return le résultat de la confirmation
     * @throws PaymentException en cas d'erreur de paiement
     */
    Map<String, Object> confirmPayment(String paymentIntentId);

    /**
     * Annule un paiement.
     * 
     * @param paymentIntentId l'ID de l'intention de paiement
     * @return le résultat de l'annulation
     * @throws PaymentException en cas d'erreur de paiement
     */
    Map<String, Object> cancelPayment(String paymentIntentId);

    /**
     * Refuse un paiement.
     * 
     * @param paymentIntentId l'ID de l'intention de paiement
     * @return le résultat du refus
     * @throws PaymentException en cas d'erreur de paiement
     */
    Map<String, Object> refundPayment(String paymentIntentId);

    /**
     * Traite un webhook de paiement.
     * 
     * @param payload le corps du webhook
     * @param signature la signature du webhook
     * @param headers les en-têtes HTTP
     * @return le résultat du traitement
     * @throws PaymentException en cas d'erreur de traitement
     */
    Map<String, Object> processWebhook(String payload, String signature, Map<String, String> headers);

    /**
     * Récupère les détails d'un paiement.
     * 
     * @param paymentId l'ID du paiement
     * @return les détails du paiement
     * @throws PaymentException en cas d'erreur
     */
    Map<String, Object> getPaymentDetails(String paymentId);

    /**
     * Vérifie la signature d'un webhook.
     * 
     * @param payload le corps du webhook
     * @param signature la signature à vérifier
     * @return true si la signature est valide, false sinon
     */
    boolean verifyWebhookSignature(String payload, String signature);

    /**
     * Met à jour le statut de paiement d'une réservation.
     * 
     * @param reservationId l'ID de la réservation
     * @param paymentId l'ID du paiement externe
     * @param status le nouveau statut
     * @return la réservation mise à jour
     * @throws ResourceNotFoundException si la réservation n'existe pas
     */
    Reservation updateReservationPaymentStatus(Long reservationId, String paymentId, String status);

    /**
     * Crée un client de paiement.
     * 
     * @param userId l'ID de l'utilisateur
     * @param email l'email du client
     * @return les détails du client créé
     * @throws ResourceNotFoundException si l'utilisateur n'existe pas
     * @throws PaymentException en cas d'erreur de création
     */
    Map<String, Object> createPaymentCustomer(Long userId, String email);

    /**
     * Récupère un client de paiement.
     * 
     * @param userId l'ID de l'utilisateur
     * @return les détails du client
     * @throws ResourceNotFoundException si l'utilisateur n'existe pas
     * @throws PaymentException en cas d'erreur
     */
    Map<String, Object> getPaymentCustomer(Long userId);

    /**
     * Sauvegarde une méthode de paiement pour un client.
     * 
     * @param userId l'ID de l'utilisateur
     * @param paymentMethodId l'ID de la méthode de paiement
     * @return les détails de la méthode sauvegardée
     * @throws ResourceNotFoundException si l'utilisateur n'existe pas
     * @throws PaymentException en cas d'erreur
     */
    Map<String, Object> savePaymentMethod(Long userId, String paymentMethodId);

    /**
     * Récupère les méthodes de paiement d'un client.
     * 
     * @param userId l'ID de l'utilisateur
     * @return la liste des méthodes de paiement
     * @throws ResourceNotFoundException si l'utilisateur n'existe pas
     * @throws PaymentException en cas d'erreur
     */
    java.util.List<Map<String, Object>> getPaymentMethods(Long userId);

    /**
     * Supprime une méthode de paiement.
     * 
     * @param userId l'ID de l'utilisateur
     * @param paymentMethodId l'ID de la méthode de paiement
     * @return true si supprimée, false sinon
     * @throws ResourceNotFoundException si l'utilisateur n'existe pas
     * @throws PaymentException en cas d'erreur
     */
    boolean deletePaymentMethod(Long userId, String paymentMethodId);

    /**
     * Calcule les frais de transaction.
     * 
     * @param amount le montant de la transaction
     * @param paymentMethod la méthode de paiement
     * @return les frais de transaction
     */
    BigDecimal calculateTransactionFees(BigDecimal amount, String paymentMethod);

    /**
     * Vérifie si un paiement a été traité.
     * 
     * @param paymentId l'ID du paiement
     * @return true si traité, false sinon
     */
    boolean isPaymentProcessed(String paymentId);

    /**
     * Récupère l'historique des paiements d'un utilisateur.
     * 
     * @param userId l'ID de l'utilisateur
     * @param limit le nombre maximum de résultats
     * @return la liste des paiements
     * @throws ResourceNotFoundException si l'utilisateur n'existe pas
     * @throws PaymentException en cas d'erreur
     */
    java.util.List<Map<String, Object>> getPaymentHistory(Long userId, int limit);

    /**
     * Génère un rapport de paiement pour une période.
     * 
     * @param startDate date de début
     * @param endDate date de fin
     * @return le rapport de paiement
     */
    Map<String, Object> generatePaymentReport(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);

    /**
     * Teste la connexion au fournisseur de paiement.
     * 
     * @return true si la connexion fonctionne, false sinon
     */
    boolean testPaymentProviderConnection();

    /**
     * Récupère le nom du fournisseur de paiement actif.
     * 
     * @return le nom du fournisseur
     */
    String getPaymentProviderName();
}
