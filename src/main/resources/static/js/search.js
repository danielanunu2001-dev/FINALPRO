/**
 * VoyageConnect - Fonctionnalités de recherche
 * 
 * Contient les fonctionnalités JavaScript spécifiques à la recherche
 * de voyages avec filtres, suggestions et gestion des résultats.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */

(function() {
    'use strict';
    
    // ===== CONFIGURATION RECHERCHE =====
    const SEARCH_CONFIG = {
        apiBaseUrl: '/api/v1',
        debounceDelay: 300,
        minSearchLength: 2,
        maxSuggestions: 5,
        animationDuration: 200
    };
    
    // ===== ÉTAT RECHERCHE =====
    const SearchState = {
        currentQuery: '',
        currentFilters: {},
        suggestions: [],
        isLoading: false,
        results: []
    };
    
    // ===== GESTIONNAIRE DE RECHERCHE =====
    const SearchManager = {
        
        /**
         * Initialise la recherche
         */
        init() {
            this.initSearchInputs();
            this.initFilters();
            this.initSuggestions();
            this.initSortOptions();
        },
        
        /**
         * Initialise les champs de recherche
         */
        initSearchInputs() {
            const searchInputs = document.querySelectorAll('.search-input, input[name="q"]');
            
            searchInputs.forEach(input => {
                // Recherche automatique avec debouncing
                input.addEventListener('input', Utils.debounce((e) => {
                    this.handleSearchInput(e.target.value);
                }, SEARCH_CONFIG.debounceDelay));
                
                // Gestion des touches
                input.addEventListener('keydown', (e) => {
                    this.handleSearchKeydown(e);
                });
                
                // Focus/blur pour les suggestions
                input.addEventListener('focus', () => {
                    if (SearchState.currentQuery.length >= SEARCH_CONFIG.minSearchLength) {
                        this.showSuggestions();
                    }
                });
                
                input.addEventListener('blur', () => {
                    // Délai pour permettre le clic sur les suggestions
                    setTimeout(() => this.hideSuggestions(), 200);
                });
            });
        },
        
        /**
         * Initialise les filtres
         */
        initFilters() {
            const filterForm = document.getElementById('filterForm');
            if (!filterForm) return;
            
            const filterElements = filterForm.querySelectorAll('input, select');
            
            filterElements.forEach(element => {
                // Auto-soumission pour certains filtres
                if (element.type === 'checkbox' || element.type === 'radio' || element.tagName === 'SELECT') {
                    element.addEventListener('change', () => {
                        this.applyFilters();
                    });
                }
            });
            
            // Bouton de réinitialisation
            const resetButton = filterForm.querySelector('button[type="reset"], .reset-filters');
            if (resetButton) {
                resetButton.addEventListener('click', (e) => {
                    e.preventDefault();
                    this.resetFilters();
                });
            }
        },
        
        /**
         * Initialise les suggestions
         */
        initSuggestions() {
            // Créer le conteneur de suggestions s'il n'existe pas
            if (!document.getElementById('searchSuggestions')) {
                const suggestionsContainer = document.createElement('div');
                suggestionsContainer.id = 'searchSuggestions';
                suggestionsContainer.className = 'position-absolute w-100 bg-white border rounded shadow-lg';
                suggestionsContainer.style.cssText = 'top: 100%; z-index: 1000; max-height: 300px; overflow-y: auto;';
                
                const searchInput = document.querySelector('.search-input, input[name="q"]');
                if (searchInput) {
                    searchInput.parentNode.style.position = 'relative';
                    searchInput.parentNode.appendChild(suggestionsContainer);
                }
            }
        },
        
        /**
         * Initialise les options de tri
         */
        initSortOptions() {
            const sortSelects = document.querySelectorAll('select[name="sort"], .sort-select');
            
            sortSelects.forEach(select => {
                select.addEventListener('change', () => {
                    this.updateSort(select.value);
                });
            });
        },
        
        /**
         * Gère l'entrée de recherche
         */
        async handleSearchInput(query) {
            SearchState.currentQuery = query.trim();
            
            if (SearchState.currentQuery.length < SEARCH_CONFIG.minSearchLength) {
                this.hideSuggestions();
                return;
            }
            
            await this.fetchSuggestions(SearchState.currentQuery);
        },
        
        /**
         * Gère les touches dans le champ de recherche
         */
        handleSearchKeydown(e) {
            const suggestionsContainer = document.getElementById('searchSuggestions');
            if (!suggestionsContainer) return;
            
            const suggestions = suggestionsContainer.querySelectorAll('.suggestion-item');
            let currentIndex = -1;
            
            // Trouver l'index actuel
            suggestions.forEach((item, index) => {
                if (item.classList.contains('active')) {
                    currentIndex = index;
                }
            });
            
            switch (e.key) {
                case 'ArrowDown':
                    e.preventDefault();
                    currentIndex = Math.min(currentIndex + 1, suggestions.length - 1);
                    this.highlightSuggestion(suggestions, currentIndex);
                    break;
                    
                case 'ArrowUp':
                    e.preventDefault();
                    currentIndex = Math.max(currentIndex - 1, 0);
                    this.highlightSuggestion(suggestions, currentIndex);
                    break;
                    
                case 'Enter':
                    e.preventDefault();
                    if (currentIndex >= 0) {
                        suggestions[currentIndex].click();
                    } else {
                        this.performSearch();
                    }
                    break;
                    
                case 'Escape':
                    this.hideSuggestions();
                    break;
            }
        },
        
        /**
         * Met en évidence une suggestion
         */
        highlightSuggestion(suggestions, index) {
            suggestions.forEach((item, i) => {
                if (i === index) {
                    item.classList.add('active', 'bg-primary', 'text-white');
                } else {
                    item.classList.remove('active', 'bg-primary', 'text-white');
                }
            });
        },
        
        /**
         * Récupère les suggestions de recherche
         */
        async fetchSuggestions(query) {
            if (SearchState.isLoading) return;
            
            try {
                SearchState.isLoading = true;
                this.showLoadingSuggestions();
                
                const response = await Utils.apiCall(
                    `${SEARCH_CONFIG.apiBaseUrl}/voyages/search/simple?q=${encodeURIComponent(query)}&size=${SEARCH_CONFIG.maxSuggestions}`
                );
                
                SearchState.suggestions = response.content || [];
                this.displaySuggestions(SearchState.suggestions);
                
            } catch (error) {
                console.error('Erreur lors de la récupération des suggestions:', error);
                this.showErrorSuggestions();
            } finally {
                SearchState.isLoading = false;
            }
        },
        
        /**
         * Affiche les suggestions
         */
        displaySuggestions(suggestions) {
            const container = document.getElementById('searchSuggestions');
            if (!container) return;
            
            if (suggestions.length === 0) {
                container.innerHTML = `
                    <div class="p-3 text-muted text-center">
                        <i class="fas fa-search me-2"></i>Aucun résultat trouvé
                    </div>
                `;
            } else {
                container.innerHTML = suggestions.map(voyage => `
                    <div class="suggestion-item p-3 border-bottom cursor-pointer hover-bg-light" 
                         onclick="SearchManager.selectSuggestion(${voyage.id})">
                        <div class="d-flex align-items-center">
                            <img src="${voyage.imageUrl}" alt="${voyage.title}" 
                                 class="me-3" style="width: 60px; height: 60px; object-fit: cover; border-radius: 8px;">
                            <div class="flex-grow-1">
                                <div class="fw-bold text-truncate">${voyage.title}</div>
                                <div class="text-muted small">
                                    <i class="fas fa-map-marker-alt me-1"></i>
                                    ${voyage.destination.city}, ${voyage.destination.country}
                                </div>
                                <div class="text-primary fw-bold">${Utils.formatPrice(voyage.price)}</div>
                            </div>
                            <div class="text-muted">
                                <i class="fas fa-arrow-right"></i>
                            </div>
                        </div>
                    </div>
                `).join('');
            }
            
            this.showSuggestions();
        },
        
        /**
         * Affiche l'état de chargement des suggestions
         */
        showLoadingSuggestions() {
            const container = document.getElementById('searchSuggestions');
            if (!container) return;
            
            container.innerHTML = `
                <div class="p-3 text-center text-muted">
                    <div class="spinner-border spinner-border-sm me-2" role="status"></div>
                    Recherche en cours...
                </div>
            `;
            
            this.showSuggestions();
        },
        
        /**
         * Affiche une erreur de suggestions
         */
        showErrorSuggestions() {
            const container = document.getElementById('searchSuggestions');
            if (!container) return;
            
            container.innerHTML = `
                <div class="p-3 text-center text-danger">
                    <i class="fas fa-exclamation-triangle me-2"></i>
                    Erreur lors de la recherche
                </div>
            `;
            
            this.showSuggestions();
        },
        
        /**
         * Affiche les suggestions avec animation
         */
        showSuggestions() {
            const container = document.getElementById('searchSuggestions');
            if (!container) return;
            
            Animations.fadeIn(container, SEARCH_CONFIG.animationDuration);
        },
        
        /**
         * Masque les suggestions
         */
        hideSuggestions() {
            const container = document.getElementById('searchSuggestions');
            if (container) {
                container.style.display = 'none';
            }
        },
        
        /**
         * Sélectionne une suggestion
         */
        selectSuggestion(voyageId) {
            this.hideSuggestions();
            window.location.href = `/details/voyage/${voyageId}`;
        },
        
        /**
         * Effectue la recherche principale
         */
        async performSearch() {
            const query = SearchState.currentQuery;
            const filters = this.getCurrentFilters();
            
            try {
                Utils.toggleLoader(true);
                
                const response = await Utils.apiCall(`${SEARCH_CONFIG.apiBaseUrl}/voyages/search`, {
                    method: 'POST',
                    body: JSON.stringify({
                        query,
                        ...filters
                    })
                });
                
                SearchState.results = response.content || [];
                this.displayResults(SearchState.results);
                
                // Mettre à jour l'URL
                this.updateURL(query, filters);
                
            } catch (error) {
                console.error('Erreur lors de la recherche:', error);
                Utils.showNotification('Erreur lors de la recherche', 'danger');
            } finally {
                Utils.toggleLoader(false);
            }
        },
        
        /**
         * Applique les filtres
         */
        async applyFilters() {
            const filters = this.getCurrentFilters();
            
            try {
                Utils.toggleLoader(true);
                
                const response = await Utils.apiCall(`${SEARCH_CONFIG.apiBaseUrl}/voyages/search`, {
                    method: 'POST',
                    body: JSON.stringify({
                        query: SearchState.currentQuery,
                        ...filters
                    })
                });
                
                SearchState.results = response.content || [];
                this.displayResults(SearchState.results);
                this.updateURL(SearchState.currentQuery, filters);
                
            } catch (error) {
                console.error('Erreur lors de l\'application des filtres:', error);
                Utils.showNotification('Erreur lors de l\'application des filtres', 'danger');
            } finally {
                Utils.toggleLoader(false);
            }
        },
        
        /**
         * Récupère les filtres actuels
         */
        getCurrentFilters() {
            const filterForm = document.getElementById('filterForm');
            if (!filterForm) return {};
            
            const filters = {};
            const formData = new FormData(filterForm);
            
            for (const [key, value] of formData.entries()) {
                if (value) {
                    // Gérer les champs multiples
                    if (filters[key]) {
                        if (Array.isArray(filters[key])) {
                            filters[key].push(value);
                        } else {
                            filters[key] = [filters[key], value];
                        }
                    } else {
                        filters[key] = value;
                    }
                }
            }
            
            return filters;
        },
        
        /**
         * Réinitialise les filtres
         */
        resetFilters() {
            const filterForm = document.getElementById('filterForm');
            if (filterForm) {
                filterForm.reset();
                this.applyFilters();
            }
        },
        
        /**
         * Met à jour le tri
         */
        async updateSort(sortValue) {
            const [sortBy, direction] = sortValue.split('-');
            
            try {
                Utils.toggleLoader(true);
                
                const response = await Utils.apiCall(`${SEARCH_CONFIG.apiBaseUrl}/voyages/search`, {
                    method: 'POST',
                    body: JSON.stringify({
                        query: SearchState.currentQuery,
                        ...this.getCurrentFilters(),
                        sortBy,
                        sortDirection: direction
                    })
                });
                
                SearchState.results = response.content || [];
                this.displayResults(SearchState.results);
                
            } catch (error) {
                console.error('Erreur lors du tri:', error);
                Utils.showNotification('Erreur lors du tri', 'danger');
            } finally {
                Utils.toggleLoader(false);
            }
        },
        
        /**
         * Affiche les résultats de recherche
         */
        displayResults(results) {
            const resultsContainer = document.getElementById('searchResults');
            if (!resultsContainer) return;
            
            if (results.length === 0) {
                resultsContainer.innerHTML = `
                    <div class="col-12">
                        <div class="text-center py-5">
                            <i class="fas fa-search fa-3x text-muted mb-3"></i>
                            <h4>Aucun voyage trouvé</h4>
                            <p class="text-muted">Essayez de modifier vos critères de recherche</p>
                            <button class="btn btn-primary" onclick="SearchManager.resetFilters()">
                                Réinitialiser les filtres
                            </button>
                        </div>
                    </div>
                `;
            } else {
                resultsContainer.innerHTML = results.map(voyage => this.createVoyageCard(voyage)).join('');
            }
            
            // Mettre à jour le compteur de résultats
            this.updateResultsCount(results.length);
        },
        
        /**
         * Crée une carte de voyage pour les résultats
         */
        createVoyageCard(voyage) {
            return `
                <div class="col-lg-4 col-md-6 mb-4">
                    <div class="card h-100 voyage-card">
                        <div class="position-relative">
                            <img src="${voyage.imageUrl}" class="card-img-top" alt="${voyage.title}">
                            ${voyage.hasDiscount ? `
                                <span class="badge bg-danger position-absolute top-0 start-0 m-2">
                                    -${voyage.discountPercentage}%
                                </span>
                            ` : ''}
                            ${voyage.isFeatured ? `
                                <span class="badge bg-warning position-absolute top-0 end-0 m-2">
                                    <i class="fas fa-star"></i> Vedette
                                </span>
                            ` : ''}
                        </div>
                        <div class="card-body d-flex flex-column">
                            <h5 class="card-title">${voyage.title}</h5>
                            <p class="card-text text-muted small">
                                <i class="fas fa-map-marker-alt"></i> ${voyage.destination.city}, ${voyage.destination.country}
                            </p>
                            <p class="card-text">${voyage.description}</p>
                            <div class="voyage-info mt-auto">
                                <div class="d-flex justify-content-between align-items-center mb-2">
                                    <span class="badge bg-info">
                                        <i class="fas fa-calendar"></i> ${voyage.durationDays} jours
                                    </span>
                                    <span class="badge bg-secondary">
                                        <i class="fas fa-signal"></i> ${voyage.difficultyLevel}
                                    </span>
                                </div>
                                <div class="d-flex justify-content-between align-items-center">
                                    <div>
                                        ${voyage.hasDiscount ? `
                                            <span class="text-decoration-line-through text-muted small">
                                                ${Utils.formatPrice(voyage.originalPrice)}
                                            </span>
                                        ` : ''}
                                        <span class="h5 text-primary mb-0">
                                            ${Utils.formatPrice(voyage.price)}
                                        </span>
                                        <small class="text-muted">/pers</small>
                                    </div>
                                    <div>
                                        <button class="btn btn-sm btn-outline-primary me-1" 
                                                onclick="addToFavorites(${voyage.id})">
                                            <i class="fas fa-heart"></i>
                                        </button>
                                        <a href="/details/voyage/${voyage.id}" class="btn btn-sm btn-primary">
                                            Détails
                                        </a>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            `;
        },
        
        /**
         * Met à jour le compteur de résultats
         */
        updateResultsCount(count) {
            const countElement = document.getElementById('resultsCount');
            if (countElement) {
                countElement.textContent = count;
            }
        },
        
        /**
         * Met à jour l'URL avec les paramètres de recherche
         */
        updateURL(query, filters) {
            const url = new URL(window.location);
            
            // Mettre à jour le query
            if (query) {
                url.searchParams.set('q', query);
            } else {
                url.searchParams.delete('q');
            }
            
            // Mettre à jour les filtres
            Object.keys(filters).forEach(key => {
                if (filters[key]) {
                    url.searchParams.set(key, filters[key]);
                } else {
                    url.searchParams.delete(key);
                }
            });
            
            // Mettre à jour l'historique sans recharger
            window.history.pushState({}, '', url);
        }
    };
    
    // ===== INITIALISATION =====
    document.addEventListener('DOMContentLoaded', function() {
        SearchManager.init();
        
        // Gestion du retour en arrière du navigateur
        window.addEventListener('popstate', () => {
            const urlParams = new URLSearchParams(window.location.search);
            const query = urlParams.get('q') || '';
            
            SearchState.currentQuery = query;
            SearchManager.performSearch();
        });
        
        console.log('Gestionnaire de recherche initialisé');
    });
    
    // ===== EXPORTATION =====
    window.SearchManager = SearchManager;
    
})();
