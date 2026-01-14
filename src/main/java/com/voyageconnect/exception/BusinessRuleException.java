package com.voyageconnect.exception;

/**
 * Exception levée lors d'une violation des règles métier.
 * 
 * Utilisée pour les validations qui ne sont pas des erreurs
 * techniques mais des contraintes métier spécifiques.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
public class BusinessRuleException extends VoyageConnectException {

    private String ruleName;

    public BusinessRuleException(String ruleName, String message) {
        super("BUSINESS_RULE_VIOLATION", message);
        this.ruleName = ruleName;
    }

    public BusinessRuleException(String message) {
        super("BUSINESS_RULE_VIOLATION", message);
    }

    public BusinessRuleException(String message, Throwable cause) {
        super("BUSINESS_RULE_VIOLATION", message, cause);
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }
}
