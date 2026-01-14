package com.voyageconnect.exception;

/**
 * Exception levée lors d'un conflit de verrouillage optimiste.
 * 
 * Utilisée lorsque @Version détecte une modification concurrente
 * d'une entité pendant une transaction.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
public class OptimisticLockingException extends VoyageConnectException {

    private Long entityId;
    private Long currentVersion;
    private Long expectedVersion;

    public OptimisticLockingException(String entityType, Long entityId, Long currentVersion, Long expectedVersion) {
        super("OPTIMISTIC_LOCKING", 
              String.format("Conflit de modification sur %s ID %d: version attendue %d, version actuelle %d", 
                          entityType, entityId, expectedVersion, currentVersion));
        this.entityId = entityId;
        this.currentVersion = currentVersion;
        this.expectedVersion = expectedVersion;
    }

    public OptimisticLockingException(String message) {
        super("OPTIMISTIC_LOCKING", message);
    }

    public Long getEntityId() {
        return entityId;
    }

    public Long getCurrentVersion() {
        return currentVersion;
    }

    public Long getExpectedVersion() {
        return expectedVersion;
    }
}
