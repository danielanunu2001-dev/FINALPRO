package com.voyageconnect.exception;

/**
 * Exception levée lorsqu'il n'y a pas suffisamment de places/disponibilité.
 * 
 * Utilisée pour les réservations de voyages, hôtels ou vols
 * lorsque le nombre de places demandées dépasse la disponibilité.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
public class InsufficientAvailabilityException extends VoyageConnectException {

    private int requested;
    private int available;

    public InsufficientAvailabilityException(String resourceType, int requested, int available) {
        super("INSUFFICIENT_AVAILABILITY", 
              String.format("Pas assez de %s disponibles: %d demandées, %d disponibles", resourceType, requested, available));
        this.requested = requested;
        this.available = available;
    }

    public InsufficientAvailabilityException(String message) {
        super("INSUFFICIENT_AVAILABILITY", message);
    }

    public int getRequested() {
        return requested;
    }

    public int getAvailable() {
        return available;
    }
}
