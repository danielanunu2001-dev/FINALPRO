package com.voyageconnect.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Point d'entrée d'authentification personnalisé.
 * 
 * Gère les réponses pour les requêtes non authentifiées,
 * avec support pour les requêtes web et API.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    public CustomAuthenticationEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Gère les requêtes non authentifiées.
     * 
     * @param request la requête HTTP
     * @param response la réponse HTTP
     * @param authException l'exception d'authentification
     * @throws IOException en cas d'erreur d'E/S
     * @throws ServletException en cas d'erreur de servlet
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {

        // Vérifier si c'est une requête API
        if (isApiRequest(request)) {
            handleApiRequest(response, authException);
        } else {
            handleWebRequest(request, response, authException);
        }
    }

    /**
     * Gère les requêtes API non authentifiées.
     * 
     * @param response la réponse HTTP
     * @param authException l'exception d'authentification
     * @throws IOException en cas d'erreur d'E/S
     */
    private void handleApiRequest(HttpServletResponse response, AuthenticationException authException) 
            throws IOException {
        
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> body = new HashMap<>();
        body.put("status", HttpServletResponse.SC_UNAUTHORIZED);
        body.put("error", "Non authentifié");
        body.put("message", "L'authentification est requise pour accéder à cette ressource");
        body.put("timestamp", LocalDateTime.now());
        body.put("path", request.getRequestURI());

        objectMapper.writeValue(response.getWriter(), body);
    }

    /**
     * Gère les requêtes web non authentifiées.
     * 
     * @param request la requête HTTP
     * @param response la réponse HTTP
     * @param authException l'exception d'authentification
     * @throws IOException en cas d'erreur d'E/S
     */
    private void handleWebRequest(HttpServletRequest request, HttpServletResponse response,
                                AuthenticationException authException) throws IOException {
        
        // Rediriger vers la page de connexion
        String redirectUrl = "/auth/login";
        
        // Ajouter des paramètres si nécessaire
        if (request.getRequestURI().startsWith("/api/")) {
            redirectUrl += "?from_api=true";
        } else {
            redirectUrl += "?from=" + request.getRequestURI();
        }

        response.sendRedirect(redirectUrl);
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
}
