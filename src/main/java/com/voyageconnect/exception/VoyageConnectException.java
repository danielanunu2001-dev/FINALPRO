package com.voyageconnect.exception;

/**
 * Exception de base pour l'application VoyageConnect.
 * 
 * Cette classe sert de classe mère pour toutes les exceptions
 * métiers spécifiques à l'application.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
public class VoyageConnectException extends RuntimeException {

    private String errorCode;

    public VoyageConnectException(String message) {
        super(message);
    }

    public VoyageConnectException(String message, Throwable cause) {
        super(message, cause);
    }

    public VoyageConnectException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public VoyageConnectException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
}
