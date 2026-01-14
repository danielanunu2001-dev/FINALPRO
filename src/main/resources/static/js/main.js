/**
 * VoyageConnect - Scripts JavaScript principaux
 * 
 * Contient les fonctionnalités JavaScript communes pour l'application
 * avec gestion des interactions utilisateur et animations.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */

// ===== VARIABLES GLOBALES =====
const VoyageConnect = {
    // Configuration
    config: {
        apiBaseUrl: '/api/v1',
        debounceDelay: 300,
        animationDuration: 300
    },
    
    // État de l'application
    state: {
        cart: [],
        favorites: [],
        user: null,
        isLoading: false
    }
};

// ===== UTILITAIRES =====
const Utils = {
    
    /**
     * Débouce une fonction pour limiter les appels
     */
    debounce(func, wait) {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                clearTimeout(timeout);
                func(...args);
            };
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
        };
    },
    
    /**
     * Formate un prix en euros
     */
    formatPrice(price) {
        return new Intl.NumberFormat('fr-FR', {
            style: 'currency',
            currency: 'EUR'
        }).format(price);
    },
    
    /**
     * Formate une date
     */
    formatDate(date, options = {}) {
        const defaultOptions = {
            year: 'numeric',
            month: 'long',
            day: 'numeric'
        };
        return new Intl.DateTimeFormat('fr-FR', { ...defaultOptions, ...options }).format(new Date(date));
    },
    
    /**
     * Affiche/masque un loader
     */
    toggleLoader(show) {
        const loader = document.getElementById('globalLoader');
        if (loader) {
            loader.style.display = show ? 'flex' : 'none';
        }
        VoyageConnect.state.isLoading = show;
    },
    
    /**
     * Affiche une notification
     */
    showNotification(message, type = 'info') {
        const notification = document.createElement('div');
        notification.className = `alert alert-${type} alert-dismissible fade show position-fixed`;
        notification.style.cssText = 'top: 20px; right: 20px; z-index: 9999; min-width: 300px;';
        notification.innerHTML = `
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        `;
        
        document.body.appendChild(notification);
        
        // Auto-suppression après 5 secondes
        setTimeout(() => {
            if (notification.parentNode) {
                notification.remove();
            }
        }, 5000);
    },
    
    /**
     * Récupère le token CSRF
     */
    getCsrfToken() {
        const meta = document.querySelector('meta[name="_csrf"]');
        return meta ? meta.getAttribute('content') : '';
    },
    
    /**
     * Récupère l'en-tête CSRF
     */
    getCsrfHeader() {
        const meta = document.querySelector('meta[name="_csrf_header"]');
        return meta ? meta.getAttribute('content') : 'X-CSRF-TOKEN';
    },
    
    /**
     * Effectue une requête API avec gestion d'erreurs
     */
    async apiCall(url, options = {}) {
        const defaultOptions = {
            headers: {
                'Content-Type': 'application/json',
                [this.getCsrfHeader()]: this.getCsrfToken()
            }
        };
        
        try {
            this.toggleLoader(true);
            const response = await fetch(url, { ...defaultOptions, ...options });
            
            if (!response.ok) {
                const error = await response.json();
                throw new Error(error.message || 'Erreur lors de la requête');
            }
            
            return await response.json();
        } catch (error) {
            console.error('API Error:', error);
            this.showNotification(error.message, 'danger');
            throw error;
        } finally {
            this.toggleLoader(false);
        }
    }
};

// ===== GESTION DU PANIER =====
const Cart = {
    
    /**
     * Ajoute un article au panier
     */
    async addItem(voyageId, participants = 1, options = []) {
        try {
            const response = await Utils.apiCall(`${VoyageConnect.config.apiBaseUrl}/cart/add`, {
                method: 'POST',
                body: JSON.stringify({
                    voyageId,
                    participants,
                    options
                })
            });
            
            VoyageConnect.state.cart = response.cart;
            this.updateCartUI();
            Utils.showNotification('Article ajouté au panier', 'success');
            
        } catch (error) {
            Utils.showNotification('Erreur lors de l\'ajout au panier', 'danger');
        }
    },
    
    /**
     * Supprime un article du panier
     */
    async removeItem(itemId) {
        try {
            const response = await Utils.apiCall(`${VoyageConnect.config.apiBaseUrl}/cart/remove/${itemId}`, {
                method: 'DELETE'
            });
            
            VoyageConnect.state.cart = response.cart;
            this.updateCartUI();
            Utils.showNotification('Article supprimé du panier', 'info');
            
        } catch (error) {
            Utils.showNotification('Erreur lors de la suppression', 'danger');
        }
    },
    
    /**
     * Met à jour l'interface du panier
     */
    updateCartUI() {
        const cartCount = document.getElementById('cartCount');
        const cartTotal = document.getElementById('cartTotal');
        
        if (cartCount) {
            const totalItems = VoyageConnect.state.cart.reduce((sum, item) => sum + item.quantity, 0);
            cartCount.textContent = totalItems;
            cartCount.style.display = totalItems > 0 ? 'inline' : 'none';
        }
        
        if (cartTotal) {
            const total = VoyageConnect.state.cart.reduce((sum, item) => sum + (item.price * item.quantity), 0);
            cartTotal.textContent = Utils.formatPrice(total);
        }
    },
    
    /**
     * Affiche le panier
     */
    show() {
        // Implémentation du panier modal
        console.log('Affichage du panier');
    }
};

// ===== GESTION DES FAVORIS =====
const Favorites = {
    
    /**
     * Ajoute aux favoris
     */
    async add(voyageId) {
        try {
            await Utils.apiCall(`${VoyageConnect.config.apiBaseUrl}/favorites/add`, {
                method: 'POST',
                body: JSON.stringify({ voyageId })
            });
            
            VoyageConnect.state.favorites.push(voyageId);
            this.updateFavoriteUI(voyageId, true);
            Utils.showNotification('Ajouté aux favoris', 'success');
            
        } catch (error) {
            Utils.showNotification('Erreur lors de l\'ajout aux favoris', 'danger');
        }
    },
    
    /**
     * Supprime des favoris
     */
    async remove(voyageId) {
        try {
            await Utils.apiCall(`${VoyageConnect.config.apiBaseUrl}/favorites/remove/${voyageId}`, {
                method: 'DELETE'
            });
            
            VoyageConnect.state.favorites = VoyageConnect.state.favorites.filter(id => id !== voyageId);
            this.updateFavoriteUI(voyageId, false);
            Utils.showNotification('Retiré des favoris', 'info');
            
        } catch (error) {
            Utils.showNotification('Erreur lors de la suppression des favoris', 'danger');
        }
    },
    
    /**
     * Met à jour l'interface des favoris
     */
    updateFavoriteUI(voyageId, isFavorite) {
        const buttons = document.querySelectorAll(`[data-favorite-voyage="${voyageId}"]`);
        buttons.forEach(button => {
            if (isFavorite) {
                button.classList.remove('btn-outline-primary');
                button.classList.add('btn-danger');
                button.innerHTML = '<i class="fas fa-heart"></i>';
            } else {
                button.classList.remove('btn-danger');
                button.classList.add('btn-outline-primary');
                button.innerHTML = '<i class="far fa-heart"></i>';
            }
        });
    },
    
    /**
     * Vérifie si un voyage est en favoris
     */
    isFavorite(voyageId) {
        return VoyageConnect.state.favorites.includes(voyageId);
    }
};

// ===== RECHERCHE =====
const Search = {
    
    /**
     * Recherche automatique avec debouncing
     */
    initAutoSearch() {
        const searchInput = document.getElementById('searchInput');
        if (searchInput) {
            searchInput.addEventListener('input', Utils.debounce((e) => {
                this.performSearch(e.target.value);
            }, VoyageConnect.config.debounceDelay));
        }
    },
    
    /**
     * Effectue une recherche
     */
    async performSearch(query) {
        if (query.length < 2) {
            this.hideSuggestions();
            return;
        }
        
        try {
            const results = await Utils.apiCall(`${VoyageConnect.config.apiBaseUrl}/voyages/search/simple?q=${encodeURIComponent(query)}&size=5`);
            this.showSuggestions(results.content);
        } catch (error) {
            console.error('Search error:', error);
        }
    },
    
    /**
     * Affiche les suggestions de recherche
     */
    showSuggestions(results) {
        const suggestionsContainer = document.getElementById('searchSuggestions');
        if (!suggestionsContainer) return;
        
        if (results.length === 0) {
            suggestionsContainer.innerHTML = '<div class="p-3 text-muted">Aucun résultat trouvé</div>';
        } else {
            suggestionsContainer.innerHTML = results.map(voyage => `
                <a href="/details/voyage/${voyage.id}" class="d-block p-3 text-decoration-none border-bottom">
                    <div class="d-flex align-items-center">
                        <img src="${voyage.imageUrl}" alt="${voyage.title}" class="me-3" style="width: 50px; height: 50px; object-fit: cover; border-radius: 8px;">
                        <div>
                            <div class="fw-bold">${voyage.title}</div>
                            <div class="text-muted small">${voyage.destination.city}, ${voyage.destination.country}</div>
                            <div class="text-primary fw-bold">${Utils.formatPrice(voyage.price)}</div>
                        </div>
                    </div>
                </a>
            `).join('');
        }
        
        suggestionsContainer.style.display = 'block';
    },
    
    /**
     * Masque les suggestions
     */
    hideSuggestions() {
        const suggestionsContainer = document.getElementById('searchSuggestions');
        if (suggestionsContainer) {
            suggestionsContainer.style.display = 'none';
        }
    }
};

// ===== GESTION DES IMAGES =====
const ImageGallery = {
    
    /**
     * Initialise une galerie d'images
     */
    init(galleryId) {
        const gallery = document.getElementById(galleryId);
        if (!gallery) return;
        
        const mainImage = gallery.querySelector('.main-image');
        const thumbnails = gallery.querySelectorAll('.thumbnail');
        
        thumbnails.forEach(thumbnail => {
            thumbnail.addEventListener('click', () => {
                this.changeImage(mainImage, thumbnail.src);
                this.updateThumbnailActive(thumbnails, thumbnail);
            });
        });
    },
    
    /**
     * Change l'image principale
     */
    changeImage(mainImage, newSrc) {
        mainImage.style.opacity = '0';
        setTimeout(() => {
            mainImage.src = newSrc;
            mainImage.style.opacity = '1';
        }, 200);
    },
    
    /**
     * Met à jour la miniature active
     */
    updateThumbnailActive(thumbnails, activeThumbnail) {
        thumbnails.forEach(thumb => {
            thumb.classList.remove('border-primary', 'border-2');
            thumb.classList.add('border-secondary');
        });
        activeThumbnail.classList.remove('border-secondary');
        activeThumbnail.classList.add('border-primary', 'border-2');
    }
};

// ===== VALIDATION =====
const Validation = {
    
    /**
     * Valide un formulaire
     */
    validateForm(formId) {
        const form = document.getElementById(formId);
        if (!form) return true;
        
        const inputs = form.querySelectorAll('input[required], select[required], textarea[required]');
        let isValid = true;
        
        inputs.forEach(input => {
            if (!this.validateField(input)) {
                isValid = false;
            }
        });
        
        return isValid;
    },
    
    /**
     * Valide un champ individuel
     */
    validateField(field) {
        const value = field.value.trim();
        let isValid = true;
        let message = '';
        
        // Validation basique
        if (field.hasAttribute('required') && !value) {
            isValid = false;
            message = 'Ce champ est obligatoire';
        } else if (field.type === 'email' && value && !this.isValidEmail(value)) {
            isValid = false;
            message = 'Email invalide';
        } else if (field.type === 'tel' && value && !this.isValidPhone(value)) {
            isValid = false;
            message = 'Numéro de téléphone invalide';
        }
        
        this.showFieldValidation(field, isValid, message);
        return isValid;
    },
    
    /**
     * Affiche la validation d'un champ
     */
    showFieldValidation(field, isValid, message) {
        const feedback = field.parentNode.querySelector('.invalid-feedback') || 
                        field.parentNode.querySelector('.text-danger');
        
        if (!isValid) {
            field.classList.add('is-invalid');
            if (feedback) {
                feedback.textContent = message;
                feedback.style.display = 'block';
            }
        } else {
            field.classList.remove('is-invalid');
            if (feedback) {
                feedback.style.display = 'none';
            }
        }
    },
    
    /**
     * Vérifie si un email est valide
     */
    isValidEmail(email) {
        return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
    },
    
    /**
     * Vérifie si un numéro de téléphone est valide
     */
    isValidPhone(phone) {
        return /^[\+]?[(]?[0-9]{1,4}[)]?[-\s\.]?[(]?[0-9]{1,4}[)]?[-\s\.]?[0-9]{1,9}$/.test(phone);
    }
};

// ===== ANIMATIONS =====
const Animations = {
    
    /**
     * Animation de fade-in
     */
    fadeIn(element, duration = 300) {
        element.style.opacity = '0';
        element.style.display = 'block';
        
        let start = null;
        const animate = (timestamp) => {
            if (!start) start = timestamp;
            const progress = timestamp - start;
            const opacity = Math.min(progress / duration, 1);
            
            element.style.opacity = opacity;
            
            if (progress < duration) {
                requestAnimationFrame(animate);
            }
        };
        
        requestAnimationFrame(animate);
    },
    
    /**
     * Animation de fade-out
     */
    fadeOut(element, duration = 300) {
        element.style.opacity = '1';
        
        let start = null;
        const animate = (timestamp) => {
            if (!start) start = timestamp;
            const progress = timestamp - start;
            const opacity = Math.max(1 - (progress / duration), 0);
            
            element.style.opacity = opacity;
            
            if (progress < duration) {
                requestAnimationFrame(animate);
            } else {
                element.style.display = 'none';
            }
        };
        
        requestAnimationFrame(animate);
    },
    
    /**
     * Animation de slide
     */
    slideIn(element, direction = 'down', duration = 300) {
        element.style.display = 'block';
        const transform = direction === 'down' ? 'translateY(-20px)' : 'translateY(20px)';
        element.style.transform = transform;
        element.style.opacity = '0';
        
        setTimeout(() => {
            element.style.transition = `all ${duration}ms ease-out`;
            element.style.transform = 'translateY(0)';
            element.style.opacity = '1';
        }, 10);
    }
};

// ===== INITIALISATION =====
document.addEventListener('DOMContentLoaded', function() {
    
    // Initialisation des composants
    Search.initAutoSearch();
    Cart.updateCartUI();
    
    // Gestion du scroll pour le bouton "retour en haut"
    const backToTopButton = document.getElementById('backToTop');
    if (backToTopButton) {
        window.addEventListener('scroll', () => {
            if (window.pageYOffset > 300) {
                backToTopButton.classList.add('show');
            } else {
                backToTopButton.classList.remove('show');
            }
        });
        
        backToTopButton.addEventListener('click', () => {
            window.scrollTo({ top: 0, behavior: 'smooth' });
        });
    }
    
    // Gestion des tooltips Bootstrap
    const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });
    
    // Gestion des popovers Bootstrap
    const popoverTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="popover"]'));
    popoverTriggerList.map(function (popoverTriggerEl) {
        return new bootstrap.Popover(popoverTriggerEl);
    });
    
    // Animation des éléments au scroll
    const observerOptions = {
        threshold: 0.1,
        rootMargin: '0px 0px -50px 0px'
    };
    
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('fade-in');
                observer.unobserve(entry.target);
            }
        });
    }, observerOptions);
    
    // Observer les éléments à animer
    document.querySelectorAll('.card, .feature-icon').forEach(el => {
        observer.observe(el);
    });
    
    // Gestion des formulaires
    document.querySelectorAll('form').forEach(form => {
        form.addEventListener('submit', (e) => {
            if (!Validation.validateForm(form.id)) {
                e.preventDefault();
                Utils.showNotification('Veuillez corriger les erreurs du formulaire', 'warning');
            }
        });
    });
    
    // Gestion des champs en temps réel
    document.querySelectorAll('input, select, textarea').forEach(field => {
        field.addEventListener('blur', () => {
            Validation.validateField(field);
        });
    });
    
    console.log('VoyageConnect initialisé avec succès');
});

// ===== FONCTIONS GLOBALES =====
window.VoyageConnect = VoyageConnect;
window.Utils = Utils;
window.Cart = Cart;
window.Favorites = Favorites;
window.Search = Search;
window.ImageGallery = ImageGallery;
window.Validation = Validation;
window.Animations = Animations;

// Fonctions globales pour les attributs onclick
window.addToFavorites = (voyageId) => {
    if (Favorites.isFavorite(voyageId)) {
        Favorites.remove(voyageId);
    } else {
        Favorites.add(voyageId);
    }
};

window.addToCart = (voyageId) => {
    const participants = document.getElementById('participants')?.value || 1;
    Cart.addItem(voyageId, parseInt(participants));
};

window.toggleCart = () => {
    Cart.show();
};

window.togglePassword = (fieldId) => {
    const field = document.getElementById(fieldId);
    const icon = document.getElementById(fieldId + 'Toggle');
    
    if (field.type === 'password') {
        field.type = 'text';
        icon.classList.remove('fa-eye');
        icon.classList.add('fa-eye-slash');
    } else {
        field.type = 'password';
        icon.classList.remove('fa-eye-slash');
        icon.classList.add('fa-eye');
    }
};

window.bookNow = (voyageId) => {
    const participants = document.getElementById('participants')?.value || 1;
    window.location.href = `/booking/voyage/${voyageId}?participants=${participants}`;
};
