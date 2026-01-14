package com.voyageconnect.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.util.StringUtils;

/**
 * Repository de token CSRF personnalisé.
 * 
 * Étend CookieCsrfTokenRepository pour une gestion flexible des tokens
 * avec support pour les applications web et API.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
public class CustomCsrfTokenRepository implements CsrfTokenRepository {

    private final CookieCsrfTokenRepository delegate;

    private CustomCsrfTokenRepository(CookieCsrfTokenRepository delegate) {
        this.delegate = delegate;
    }

    /**
     * Crée un repository avec HttpOnly désactivé (pour JavaScript).
     * 
     * @return le repository CSRF personnalisé
     */
    public static CustomCsrfTokenRepository withHttpOnlyFalse() {
        CookieCsrfTokenRepository cookieRepo = CookieCsrfTokenRepository.withHttpOnlyFalse();
        cookieRepo.setCookieName("XSRF-TOKEN");
        cookieRepo.setHeaderName("X-XSRF-TOKEN");
        return new CustomCsrfTokenRepository(cookieRepo);
    }

    /**
     * Crée un repository avec HttpOnly activé (plus sécurisé).
     * 
     * @return le repository CSRF personnalisé
     */
    public static CustomCsrfTokenRepository withHttpOnlyTrue() {
        CookieCsrfTokenRepository cookieRepo = new CookieCsrfTokenRepository();
        cookieRepo.setCookieName("XSRF-TOKEN");
        cookieRepo.setHeaderName("X-XSRF-TOKEN");
        return new CustomCsrfTokenRepository(cookieRepo);
    }

    /**
     * Génère un token CSRF.
     * 
     * @param request la requête HTTP
     * @return le token CSRF généré
     */
    @Override
    public CsrfToken generateToken(HttpServletRequest request) {
        return delegate.generateToken(request);
    }

    /**
     * Sauvegarde le token CSRF.
     * 
     * @param token le token CSRF
     * @param request la requête HTTP
     * @param response la réponse HTTP
     */
    @Override
    public void saveToken(CsrfToken token, HttpServletRequest request, HttpServletResponse response) {
        // Vérifier si c'est une requête API
        if (isApiRequest(request)) {
            // Pour les API, on peut utiliser un header au lieu d'un cookie
            response.setHeader(token.getHeaderName(), token.getToken());
        } else {
            // Pour les requêtes web, utiliser le cookie
            delegate.saveToken(token, request, response);
        }
    }

    /**
     * Charge le token CSRF.
     * 
     * @param request la requête HTTP
     * @return le token CSRF chargé
     */
    @Override
    public CsrfToken loadToken(HttpServletRequest request) {
        // Essayer de charger depuis le header d'abord (pour les API)
        String tokenValue = request.getHeader(delegate.getHeaderName());
        
        if (StringUtils.hasText(tokenValue)) {
            return new LazyCsrfToken(delegate::generateToken, delegate.getHeaderName(), tokenValue);
        }
        
        // Sinon, charger depuis le cookie (pour les requêtes web)
        return delegate.loadToken(request);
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
     * Token CSRF paresseux pour optimiser les performances.
     */
    private static class LazyCsrfToken implements CsrfToken {
        private final java.util.function.Supplier<CsrfToken> tokenSupplier;
        private final String headerName;
        private final String tokenValue;
        private CsrfToken delegate;

        public LazyCsrfToken(java.util.function.Supplier<CsrfToken> tokenSupplier, 
                           String headerName, String tokenValue) {
            this.tokenSupplier = tokenSupplier;
            this.headerName = headerName;
            this.tokenValue = tokenValue;
        }

        @Override
        public String getHeaderName() {
            return headerName;
        }

        @Override
        public String getParameterName() {
            return getDelegate().getParameterName();
        }

        @Override
        public String getToken() {
            return tokenValue;
        }

        private CsrfToken getDelegate() {
            if (this.delegate == null) {
                this.delegate = this.tokenSupplier.get();
            }
            return this.delegate;
        }
    }
}
