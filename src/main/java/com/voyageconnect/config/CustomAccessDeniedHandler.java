package com.voyageconnect.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Gestionnaire d'accès refusé personnalisé.
 * 
 * Gère les réponses pour les requêtes non autorisées,
 * avec support pour les requêtes web et API.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    public CustomAccessDeniedHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Gère les requêtes non autorisées.
     * 
     * @param request la requête HTTP
     * @param response la réponse HTTP
     * @param accessDeniedException l'exception d'accès refusé
     * @throws IOException en cas d'erreur d'E/S
     * @throws ServletException en cas d'erreur de servlet
     */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                        AccessDeniedException accessDeniedException) throws IOException, ServletException {

        // Vérifier si c'est une requête API
        if (isApiRequest(request)) {
            handleApiRequest(response, accessDeniedException);
        } else {
            handleWebRequest(request, response, accessDeniedException);
        }
    }

    /**
     * Gère les requêtes API non autorisées.
     * 
     * @param response la réponse HTTP
     * @param accessDeniedException l'exception d'accès refusé
     * @throws IOException en cas d'erreur d'E/S
     */
    private void handleApiRequest(HttpServletResponse response, AccessDeniedException accessDeniedException) 
            throws IOException {
        
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> body = new HashMap<>();
        body.put("status", HttpServletResponse.SC_FORBIDDEN);
        body.put("error", "Accès refusé");
        body.put("message", "Vous n'avez pas les permissions nécessaires pour accéder à cette ressource");
        body.put("timestamp", LocalDateTime.now());
        body.put("path", request.getRequestURI());

        objectMapper.writeValue(response.getWriter(), body);
    }

    /**
     * Gère les requêtes web non autorisées.
     * 
     * @param request la requête HTTP
     * @param response la réponse HTTP
     * @param accessDeniedException l'exception d'accès refusé
     * @throws IOException en cas d'erreur d'E/S
     */
    private void handleWebRequest(HttpServletRequest request, HttpServletResponse response,
                                AccessDeniedException accessDeniedException) throws IOException {
        
        // Rediriger vers une page d'erreur 403 personnalisée
        String referer = request.getHeader("Referer");
        String redirectUrl = "/error/403";
        
        // Ajouter un message d'erreur dans la session
        request.getSession().setAttribute("errorMessage", 
            "Vous n'avez pas les permissions nécessaires pour accéder à cette page.");
        
        // Si c'est une requête AJAX, retourner une réponse JSON
        if (isAjaxRequest(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            
            Map<String, Object> body = new HashMap<>();
            body.put("status", HttpServletResponse.SC_FORBIDDEN);
            body.put("error", "Accès refusé");
            body.put("message", "Permissions insuffisantes");
            body.put("redirect", redirectUrl);
            
            objectMapper.writeValue(response.getWriter(), body);
        } else {
            // Rediriger vers la page précédente si disponible
            if (referer != null && !referer.isEmpty()) {
                redirectUrl = referer + "?error=access_denied";
            }
            
            response.sendRedirect(redirectUrl);
        }
    }

    /**
     * Vérifie si la requête est une requête API.
     * 
     * @param request la requête HTTP
     * @return true si c'est une requête API
     */
    private boolean isApiRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String acceptHeader = request.getHeader("Accept");
        
        // Vérifier le chemin de l'URI
        if (uri.startsWith("/api/")) {
            return true;
        }
        
        // Vérifier l'en-tête Accept
        if (acceptHeader != null) {
            return acceptHeader.contains("application/json") || 
                   acceptHeader.contains("application/hal+json");
        }
        
        // Vérifier le paramètre de format
        String format = request.getParameter("format");
        return "json".equals(format);
    }

    /**
     * Vérifie si la requête est une requête AJAX.
     * 
     * @param request la requête HTTP
     * @return true si c'est une requête AJAX
     */
    private boolean isAjaxRequest(HttpServletRequest request) {
        String xRequestedWith = request.getHeader("X-Requested-With");
        String acceptHeader = request.getHeader("Accept");
        
        return "XMLHttpRequest".equals(xRequestedWith) ||
               (acceptHeader != null && acceptHeader.contains("application/json"));
    }
}
