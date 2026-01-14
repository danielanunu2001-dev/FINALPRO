package com.voyageconnect.exception;

/**
 * Exception levée lors d'une erreur de paiement.
 * 
 * Utilisée pour les échecs de traitement des paiements,
 * erreurs de communication avec les fournisseurs de paiement,
 * ou problèmes de validation des informations de paiement.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
public class PaymentException extends VoyageConnectException {

    private String paymentId;
    private String paymentMethod;

    public PaymentException(String message) {
        super("PAYMENT_ERROR", message);
    }

    public PaymentException(String message, Throwable cause) {
        super("PAYMENT_ERROR", message, cause);
    }

    public PaymentException(String paymentId, String paymentMethod, String message) {
        super("PAYMENT_ERROR", message);
        this.paymentId = paymentId;
        this.paymentMethod = paymentMethod;
    }

    public PaymentException(String paymentId, String paymentMethod, String message, Throwable cause) {
        super("PAYMENT_ERROR", message, cause);
        this.paymentId = paymentId;
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }
}
