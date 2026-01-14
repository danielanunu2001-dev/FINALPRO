package com.voyageconnect.exception;

/**
 * Exception levée lors d'une tentative de création de ressource dupliquée.
 * 
 * Utilisée lorsqu'une ressource avec le même identifiant unique
 * existe déjà dans la base de données.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
public class DuplicateResourceException extends VoyageConnectException {

    public DuplicateResourceException(String resourceName, String fieldName, String value) {
        super("DUPLICATE_RESOURCE", 
              String.format("%s avec le champ '%s' = '%s' existe déjà", resourceName, fieldName, value));
    }

    public DuplicateResourceException(String message) {
        super("DUPLICATE_RESOURCE", message);
    }

    public DuplicateResourceException(String message, Throwable cause) {
        super("DUPLICATE_RESOURCE", message, cause);
    }
}
