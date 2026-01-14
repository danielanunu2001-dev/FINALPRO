package com.voyageconnect.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtre de sécurité personnalisé pour les logs et métriques.
 * 
 * Ajoute des fonctionnalités de logging, de monitoring et de sécurité
 * supplémentaires aux requêtes HTTP.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Component
public class CustomSecurityFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(CustomSecurityFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        long startTime = System.currentTimeMillis();
        String clientIP = getClientIP(request);
        String userAgent = request.getHeader("User-Agent");
        String requestURI = request.getRequestURI();
        
        // Logger les informations de la requête
        logRequest(request, clientIP, userAgent);
        
        // Ajouter des headers de sécurité
        addSecurityHeaders(response);
        
        // Vérifier la santé de la session
        checkSessionHealth(request);
        
        try {
            // Continuer la chaîne de filtres
            filterChain.doFilter(request, response);
            
            // Logger les informations de la réponse
            long duration = System.currentTimeMillis() - startTime;
            logResponse(request, response, duration, clientIP);
            
        } catch (Exception e) {
            logger.error("Erreur lors du traitement de la requête: {} - IP: {} - User-Agent: {}", 
                        requestURI, clientIP, userAgent, e);
            throw e;
        }
    }

    /**
     * Logger les informations de la requête.
     * 
     * @param request la requête HTTP
     * @param clientIP l'IP du client
     * @param userAgent le user agent
     */
    private void logRequest(HttpServletRequest request, String clientIP, String userAgent) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = (auth != null && auth.isAuthenticated()) ? auth.getName() : "anonymous";
        
        if (shouldLogRequest(request)) {
            logger.info("Requête: {} {} - IP: {} - User: {} - User-Agent: {}", 
                       request.getMethod(), request.getRequestURI(), clientIP, username, userAgent);
        }
    }

    /**
     * Logger les informations de la réponse.
     * 
     * @param request la requête HTTP
     * @param response la réponse HTTP
     * @param duration la durée de traitement
     * @param clientIP l'IP du client
     */
    private void logResponse(HttpServletRequest request, HttpServletResponse response, 
                           long duration, String clientIP) {
        if (shouldLogResponse(request, response)) {
            logger.info("Réponse: {} {} - Status: {} - Duration: {}ms - IP: {}", 
                       request.getMethod(), request.getRequestURI(), 
                       response.getStatus(), duration, clientIP);
        }
    }

    /**
     * Ajoute des headers de sécurité à la réponse.
     * 
     * @param response la réponse HTTP
     */
    private void addSecurityHeaders(HttpServletResponse response) {
        // Protection contre le clickjacking
        if (!response.containsHeader("X-Frame-Options")) {
            response.setHeader("X-Frame-Options", "DENY");
        }
        
        // Protection contre le MIME-sniffing
        if (!response.containsHeader("X-Content-Type-Options")) {
            response.setHeader("X-Content-Type-Options", "nosniff");
        }
        
        // Politique de sécurité de contenu
        if (!response.containsHeader("Content-Security-Policy")) {
            response.setHeader("Content-Security-Policy", 
                "default-src 'self'; " +
                "script-src 'self' 'unsafe-inline' 'unsafe-eval' https://cdn.jsdelivr.net https://code.jquery.com https://js.stripe.com https://www.paypal.com; " +
                "style-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net https://fonts.googleapis.com; " +
                "font-src 'self' https://fonts.gstatic.com; " +
                "img-src 'self' data: https:; " +
                "connect-src 'self' https://api.stripe.com https://www.paypal.com; " +
                "frame-src 'self' https://js.stripe.com https://www.paypal.com");
        }
        
        // Politique de référence
        if (!response.containsHeader("Referrer-Policy")) {
            response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        }
        
        // Permissions Policy
        if (!response.containsHeader("Permissions-Policy")) {
            response.setHeader("Permissions-Policy", 
                "geolocation=(), microphone=(), camera=(), payment=(), usb=()");
        }
    }

    /**
     * Vérifie la santé de la session.
     * 
     * @param request la requête HTTP
     */
    private void checkSessionHealth(HttpServletRequest request) {
        try {
            // Vérifier si la session est valide
            if (request.getSession(false) != null) {
                // Logger l'ID de session (sans informations sensibles)
                String sessionId = request.getSession().getId();
                long creationTime = request.getSession().getCreationTime();
                long lastAccessedTime = request.getSession().getLastAccessedTime();
                long maxInactiveInterval = request.getSession().getMaxInactiveInterval() * 1000L;
                
                // Vérifier si la session est expirée
                long currentTime = System.currentTimeMillis();
                boolean sessionExpired = (currentTime - lastAccessedTime) > maxInactiveInterval;
                
                if (sessionExpired) {
                    logger.warn("Session expirée détectée: {}", sessionId);
                    request.getSession().invalidate();
                }
            }
        } catch (Exception e) {
            logger.debug("Erreur lors de la vérification de la session", e);
        }
    }

    /**
     * Récupère l'IP réelle du client.
     * 
     * @param request la requête HTTP
     * @return l'IP du client
     */
    private String getClientIP(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        String xRealIP = request.getHeader("X-Real-IP");
        
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            // X-Forwarded-For peut contenir plusieurs IPs, prendre la première
            return xForwardedFor.split(",")[0].trim();
        }
        
        if (xRealIP != null && !xRealIP.isEmpty() && !"unknown".equalsIgnoreCase(xRealIP)) {
            return xRealIP;
        }
        
        return request.getRemoteAddr();
    }

    /**
     * Détermine si la requête doit être loggée.
     * 
     * @param request la requête HTTP
     * @return true si la requête doit être loggée
     */
    private boolean shouldLogRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        
        // Ne pas logger les ressources statiques
        if (uri.startsWith("/static/") || uri.startsWith("/css/") || 
            uri.startsWith("/js/") || uri.startsWith("/images/")) {
            return false;
        }
        
        // Ne pas logger les requêtes de santé
        if (uri.equals("/health") || uri.equals("/actuator/health")) {
            return false;
        }
        
        // Logger les requêtes API et les pages importantes
        return uri.startsWith("/api/") || uri.startsWith("/auth/") || 
               uri.startsWith("/admin/") || uri.startsWith("/booking/");
    }

    /**
     * Détermine si la réponse doit être loggée.
     * 
     * @param request la requête HTTP
     * @param response la réponse HTTP
     * @return true si la réponse doit être loggée
     */
    private boolean shouldLogResponse(HttpServletRequest request, HttpServletResponse response) {
        // Logger les réponses d'erreur
        if (response.getStatus() >= 400) {
            return true;
        }
        
        // Logger les réponses API
        if (request.getRequestURI().startsWith("/api/")) {
            return true;
        }
        
        // Logger les réponses d'authentification
        if (request.getRequestURI().startsWith("/auth/")) {
            return true;
        }
        
        return false;
    }
}
