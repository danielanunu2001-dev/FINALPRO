package com.voyageconnect.exception;

/**
 * Exception levée lorsqu'une ressource n'est pas trouvée.
 * 
 * Utilisée lorsqu'une recherche par ID retourne null
 * ou qu'une ressource attendue n'existe pas.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
public class ResourceNotFoundException extends VoyageConnectException {

    public ResourceNotFoundException(String resourceName, Long id) {
        super("RESOURCE_NOT_FOUND", String.format("%s avec l'ID %d n'a pas été trouvé(e)", resourceName, id));
    }

    public ResourceNotFoundException(String resourceName, String identifier) {
        super("RESOURCE_NOT_FOUND", String.format("%s avec l'identifiant '%s' n'a pas été trouvé(e)", resourceName, identifier));
    }

    public ResourceNotFoundException(String message) {
        super("RESOURCE_NOT_FOUND", message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super("RESOURCE_NOT_FOUND", message, cause);
    }
}
