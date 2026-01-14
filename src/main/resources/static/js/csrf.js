/**
 * VoyageConnect - Gestion CSRF
 * 
 * Fournit des utilitaires pour la gestion des tokens CSRF
 * dans les requêtes AJAX et les formulaires.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */

(function() {
    'use strict';
    
    // ===== CONFIGURATION CSRF =====
    const CSRF_CONFIG = {
        tokenHeader: 'X-CSRF-TOKEN',
        tokenParam: '_csrf',
        tokenMetaTag: 'meta[name="_csrf"]',
        headerMetaTag: 'meta[name="_csrf_header"]'
    };
    
    // ===== UTILITAIRES CSRF =====
    const CSRFUtils = {
        
        /**
         * Récupère le token CSRF depuis les meta tags
         */
        getToken() {
            const tokenElement = document.querySelector(CSRF_CONFIG.tokenMetaTag);
            return tokenElement ? tokenElement.getAttribute('content') : '';
        },
        
        /**
         * Récupère le nom de l'en-tête CSRF
         */
        getHeaderName() {
            const headerElement = document.querySelector(CSRF_CONFIG.headerMetaTag);
            return headerElement ? headerElement.getAttribute('content') : CSRF_CONFIG.tokenHeader;
        },
        
        /**
         * Ajoute le token CSRF à une requête fetch
         */
        addTokenToRequest(requestOptions = {}) {
            const token = this.getToken();
            const headerName = this.getHeaderName();
            
            if (!token) {
                console.warn('Token CSRF non trouvé');
                return requestOptions;
            }
            
            // Initialiser les headers si nécessaire
            const headers = requestOptions.headers || {};
            
            // Ajouter le token CSRF
            headers[headerName] = token;
            
            return {
                ...requestOptions,
                headers
            };
        },
        
        /**
         * Ajoute le token CSRF à un formulaire
         */
        addTokenToForm(form) {
            const token = this.getToken();
            if (!token || !form) {
                return;
            }
            
            // Vérifier si le token existe déjà
            let tokenInput = form.querySelector(`input[name="${CSRF_CONFIG.tokenParam}"]`);
            
            if (!tokenInput) {
                // Créer le champ caché pour le token
                tokenInput = document.createElement('input');
                tokenInput.type = 'hidden';
                tokenInput.name = CSRF_CONFIG.tokenParam;
                form.appendChild(tokenInput);
            }
            
            tokenInput.value = token;
        },
        
        /**
         * Ajoute le token CSRF à tous les formulaires de la page
         */
        addTokenToAllForms() {
            const forms = document.querySelectorAll('form');
            forms.forEach(form => {
                this.addTokenToForm(form);
            });
        },
        
        /**
         * Crée une fonction fetch avec CSRF automatique
         */
        createSecureFetch() {
            const originalFetch = window.fetch;
            
            return function(url, options = {}) {
                const secureOptions = CSRFUtils.addTokenToRequest(options);
                return originalFetch(url, secureOptions);
            };
        },
        
        /**
         * Initialise la gestion CSRF pour jQuery AJAX
         */
        initJQueryAjax() {
            if (typeof $ !== 'undefined') {
                $.ajaxSetup({
                    beforeSend: function(xhr, settings) {
                        if (!/^(GET|HEAD|OPTIONS|TRACE)$/i.test(settings.type)) {
                            xhr.setRequestHeader(CSRFUtils.getHeaderName(), CSRFUtils.getToken());
                        }
                    }
                });
            }
        },
        
        /**
         * Initialise la gestion CSRF pour Axios
         */
        initAxios() {
            if (typeof axios !== 'undefined') {
                axios.defaults.headers.common[CSRFUtils.getHeaderName()] = CSRFUtils.getToken();
            }
        },
        
        /**
         * Vérifie si le token CSRF est valide
         */
        isTokenValid() {
            const token = this.getToken();
            return token && token.length > 0;
        },
        
        /**
         * Rafraîchit le token CSRF (si nécessaire)
         */
        async refreshToken() {
            try {
                const response = await fetch('/csrf-token');
                const data = await response.json();
                
                if (data.token) {
                    // Mettre à jour le meta tag
                    const tokenElement = document.querySelector(CSRF_CONFIG.tokenMetaTag);
                    if (tokenElement) {
                        tokenElement.setAttribute('content', data.token);
                    }
                    
                    // Mettre à jour les formulaires
                    this.addTokenToAllForms();
                    
                    // Mettre à jour Axios si utilisé
                    if (typeof axios !== 'undefined') {
                        axios.defaults.headers.common[CSRFUtils.getHeaderName()] = data.token;
                    }
                    
                    return true;
                }
            } catch (error) {
                console.error('Erreur lors du rafraîchissement du token CSRF:', error);
            }
            
            return false;
        }
    };
    
    // ===== INITIALISATION AUTOMATIQUE =====
    function initializeCSRF() {
        // Ajouter le token à tous les formulaires existants
        CSRFUtils.addTokenToAllForms();
        
        // Initialiser jQuery si présent
        CSRFUtils.initJQueryAjax();
        
        // Initialiser Axios si présent
        CSRFUtils.initAxios();
        
        // Remplacer fetch par la version sécurisée
        if (typeof fetch !== 'undefined') {
            window.fetch = CSRFUtils.createSecureFetch();
        }
        
        // Observer les nouveaux formulaires ajoutés dynamiquement
        const observer = new MutationObserver((mutations) => {
            mutations.forEach((mutation) => {
                mutation.addedNodes.forEach((node) => {
                    if (node.nodeType === Node.ELEMENT_NODE) {
                        // Vérifier si c'est un formulaire ou contient des formulaires
                        if (node.tagName === 'FORM') {
                            CSRFUtils.addTokenToForm(node);
                        } else {
                            const forms = node.querySelectorAll ? node.querySelectorAll('form') : [];
                            forms.forEach(form => CSRFUtils.addTokenToForm(form));
                        }
                    }
                });
            });
        });
        
        // Observer les changements dans le body
        observer.observe(document.body, {
            childList: true,
            subtree: true
        });
        
        console.log('Protection CSRF initialisée');
    }
    
    // ===== GESTION DES ERREURS CSRF =====
    function handleCSRFError(error) {
        if (error.status === 403 && error.statusText === 'Forbidden') {
            // Tentative de rafraîchir le token
            CSRFUtils.refreshToken().then(success => {
                if (success) {
                    Utils.showNotification('Session rafraîchie, veuillez réessayer', 'info');
                } else {
                    Utils.showNotification('Erreur de session, veuillez vous reconnecter', 'warning');
                    // Rediriger vers la page de connexion
                    window.location.href = '/auth/login';
                }
            });
        }
    }
    
    // ===== EXPORTATION =====
    window.CSRFUtils = CSRFUtils;
    
    // Initialiser au chargement du DOM
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initializeCSRF);
    } else {
        initializeCSRF();
    }
    
    // Gestionnaire d'erreurs global
    window.addEventListener('unhandledrejection', (event) => {
        if (event.reason && event.reason.status === 403) {
            handleCSRFError(event.reason);
        }
    });
    
})();
