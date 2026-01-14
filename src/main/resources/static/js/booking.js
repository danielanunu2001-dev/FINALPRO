/**
 * VoyageConnect - Fonctionnalités de réservation
 * 
 * Contient les fonctionnalités JavaScript spécifiques au processus
 * de réservation avec validation, calcul de prix et paiement.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */

(function() {
    'use strict';
    
    // ===== CONFIGURATION RÉSERVATION =====
    const BOOKING_CONFIG = {
        apiBaseUrl: '/api/v1',
        paymentProviders: ['stripe', 'paypal'],
        animationDuration: 300,
        confirmationTimeout: 5000
    };
    
    // ===== ÉTAT RÉSERVATION =====
    const BookingState = {
        currentVoyage: null,
        participants: 1,
        selectedOptions: [],
        totalPrice: 0,
        availability: true,
        paymentMethod: null,
        bookingData: null
    };
    
    // ===== GESTIONNAIRE DE RÉSERVATION =====
    const BookingManager = {
        
        /**
         * Initialise la réservation
         */
        init() {
            this.initParticipantsSelector();
            this.initOptionsSelector();
            this.initPriceCalculator();
            this.initPaymentMethods();
            this.initBookingForm();
            this.loadVoyageData();
        },
        
        /**
         * Initialise le sélecteur de participants
         */
        initParticipantsSelector() {
            const participantsSelect = document.getElementById('participants');
            if (!participantsSelect) return;
            
            participantsSelect.addEventListener('change', (e) => {
                const participants = parseInt(e.target.value);
                this.updateParticipants(participants);
            });
        },
        
        /**
         * Initialise le sélecteur d'options
         */
        initOptionsSelector() {
            const optionCheckboxes = document.querySelectorAll('.booking-option input[type="checkbox"]');
            
            optionCheckboxes.forEach(checkbox => {
                checkbox.addEventListener('change', (e) => {
                    const optionId = e.target.value;
                    const optionName = e.target.dataset.optionName;
                    const optionPrice = parseFloat(e.target.dataset.optionPrice);
                    
                    if (e.target.checked) {
                        this.addOption(optionId, optionName, optionPrice);
                    } else {
                        this.removeOption(optionId);
                    }
                });
            });
        },
        
        /**
         * Initialise le calculateur de prix
         */
        initPriceCalculator() {
            // Auto-calcul lors des changements
            const priceInputs = document.querySelectorAll('[data-price-calculate]');
            priceInputs.forEach(input => {
                input.addEventListener('change', () => {
                    this.calculateTotalPrice();
                });
            });
        },
        
        /**
         * Initialise les méthodes de paiement
         */
        initPaymentMethods() {
            const paymentMethods = document.querySelectorAll('input[name="paymentMethod"]');
            
            paymentMethods.forEach(method => {
                method.addEventListener('change', (e) => {
                    this.selectPaymentMethod(e.target.value);
                });
            });
        },
        
        /**
         * Initialise le formulaire de réservation
         */
        initBookingForm() {
            const bookingForm = document.getElementById('bookingForm');
            if (!bookingForm) return;
            
            bookingForm.addEventListener('submit', (e) => {
                e.preventDefault();
                this.processBooking();
            });
            
            // Validation en temps réel
            const requiredFields = bookingForm.querySelectorAll('[required]');
            requiredFields.forEach(field => {
                field.addEventListener('blur', () => {
                    this.validateField(field);
                });
            });
        },
        
        /**
         * Charge les données du voyage
         */
        async loadVoyageData() {
            const voyageId = this.getVoyageIdFromURL();
            if (!voyageId) return;
            
            try {
                Utils.toggleLoader(true);
                
                const voyage = await Utils.apiCall(`${BOOKING_CONFIG.apiBaseUrl}/voyages/${voyageId}`);
                BookingState.currentVoyage = voyage;
                
                this.displayVoyageInfo(voyage);
                await this.checkAvailability(voyageId, BookingState.participants);
                this.calculateTotalPrice();
                
            } catch (error) {
                console.error('Erreur lors du chargement du voyage:', error);
                Utils.showNotification('Erreur lors du chargement du voyage', 'danger');
            } finally {
                Utils.toggleLoader(false);
            }
        },
        
        /**
         * Extrait l'ID du voyage depuis l'URL
         */
        getVoyageIdFromURL() {
            const urlParams = new URLSearchParams(window.location.search);
            return urlParams.get('voyageId');
        },
        
        /**
         * Affiche les informations du voyage
         */
        displayVoyageInfo(voyage) {
            // Titre
            const titleElement = document.getElementById('voyageTitle');
            if (titleElement) {
                titleElement.textContent = voyage.title;
            }
            
            // Image
            const imageElement = document.getElementById('voyageImage');
            if (imageElement) {
                imageElement.src = voyage.imageUrl;
                imageElement.alt = voyage.title;
            }
            
            // Destination
            const destinationElement = document.getElementById('voyageDestination');
            if (destinationElement) {
                destinationElement.textContent = `${voyage.destination.city}, ${voyage.destination.country}`;
            }
            
            // Dates
            const datesElement = document.getElementById('voyageDates');
            if (datesElement) {
                datesElement.textContent = `${Utils.formatDate(voyage.startDate)} - ${Utils.formatDate(voyage.endDate)}`;
            }
            
            // Durée
            const durationElement = document.getElementById('voyageDuration');
            if (durationElement) {
                durationElement.textContent = `${voyage.durationDays} jours`;
            }
            
            // Prix unitaire
            const unitPriceElement = document.getElementById('unitPrice');
            if (unitPriceElement) {
                unitPriceElement.textContent = Utils.formatPrice(voyage.price);
            }
        },
        
        /**
         * Met à jour le nombre de participants
         */
        async updateParticipants(participants) {
            BookingState.participants = participants;
            
            if (BookingState.currentVoyage) {
                await this.checkAvailability(BookingState.currentVoyage.id, participants);
            }
            
            this.calculateTotalPrice();
            this.updateParticipantsDisplay();
        },
        
        /**
         * Met à jour l'affichage des participants
         */
        updateParticipantsDisplay() {
            const participantsDisplay = document.getElementById('participantsDisplay');
            if (participantsDisplay) {
                participantsDisplay.textContent = BookingState.participants;
            }
        },
        
        /**
         * Ajoute une option
         */
        addOption(optionId, optionName, optionPrice) {
            const existingOption = BookingState.selectedOptions.find(opt => opt.id === optionId);
            
            if (!existingOption) {
                BookingState.selectedOptions.push({
                    id: optionId,
                    name: optionName,
                    price: optionPrice
                });
            }
            
            this.updateOptionsDisplay();
            this.calculateTotalPrice();
        },
        
        /**
         * Supprime une option
         */
        removeOption(optionId) {
            BookingState.selectedOptions = BookingState.selectedOptions.filter(opt => opt.id !== optionId);
            this.updateOptionsDisplay();
            this.calculateTotalPrice();
        },
        
        /**
         * Met à jour l'affichage des options
         */
        updateOptionsDisplay() {
            const optionsContainer = document.getElementById('selectedOptions');
            if (!optionsContainer) return;
            
            if (BookingState.selectedOptions.length === 0) {
                optionsContainer.innerHTML = '<p class="text-muted">Aucune option sélectionnée</p>';
            } else {
                optionsContainer.innerHTML = BookingState.selectedOptions.map(option => `
                    <div class="d-flex justify-content-between align-items-center mb-2">
                        <span>${option.name}</span>
                        <span>${Utils.formatPrice(option.price)}</span>
                    </div>
                `).join('');
            }
        },
        
        /**
         * Calcule le prix total
         */
        async calculateTotalPrice() {
            if (!BookingState.currentVoyage) return;
            
            try {
                const options = BookingState.selectedOptions.map(opt => opt.id);
                const totalPrice = await Utils.apiCall(
                    `${BOOKING_CONFIG.apiBaseUrl}/voyages/${BookingState.currentVoyage.id}/price`,
                    {
                        method: 'GET',
                        params: {
                            participants: BookingState.participants,
                            options: options.join(',')
                        }
                    }
                );
                
                BookingState.totalPrice = totalPrice;
                this.updatePriceDisplay();
                
            } catch (error) {
                console.error('Erreur lors du calcul du prix:', error);
                // Calcul fallback côté client
                this.calculatePriceFallback();
            }
        },
        
        /**
         * Calcul du prix fallback côté client
         */
        calculatePriceFallback() {
            if (!BookingState.currentVoyage) return;
            
            const basePrice = BookingState.currentVoyage.price * BookingState.participants;
            const optionsPrice = BookingState.selectedOptions.reduce((sum, opt) => sum + (opt.price * BookingState.participants), 0);
            
            BookingState.totalPrice = basePrice + optionsPrice;
            this.updatePriceDisplay();
        },
        
        /**
         * Met à jour l'affichage du prix
         */
        updatePriceDisplay() {
            const totalPriceElement = document.getElementById('totalPrice');
            if (totalPriceElement) {
                totalPriceElement.textContent = Utils.formatPrice(BookingState.totalPrice);
            }
            
            // Détail du prix
            const priceDetailsElement = document.getElementById('priceDetails');
            if (priceDetailsElement && BookingState.currentVoyage) {
                const basePrice = BookingState.currentVoyage.price * BookingState.participants;
                const optionsPrice = BookingState.selectedOptions.reduce((sum, opt) => sum + (opt.price * BookingState.participants), 0);
                
                priceDetailsElement.innerHTML = `
                    <div class="d-flex justify-content-between mb-2">
                        <span>Voyage (${BookingState.participants} × ${Utils.formatPrice(BookingState.currentVoyage.price)})</span>
                        <span>${Utils.formatPrice(basePrice)}</span>
                    </div>
                    ${BookingState.selectedOptions.length > 0 ? `
                        <div class="d-flex justify-content-between mb-2">
                            <span>Options</span>
                            <span>${Utils.formatPrice(optionsPrice)}</span>
                        </div>
                    ` : ''}
                    <div class="d-flex justify-content-between fw-bold border-top pt-2">
                        <span>Total</span>
                        <span>${Utils.formatPrice(BookingState.totalPrice)}</span>
                    </div>
                `;
            }
        },
        
        /**
         * Vérifie la disponibilité
         */
        async checkAvailability(voyageId, participants) {
            try {
                const available = await Utils.apiCall(
                    `${BOOKING_CONFIG.apiBaseUrl}/voyages/${voyageId}/availability`,
                    {
                        method: 'GET',
                        params: { participants }
                    }
                );
                
                BookingState.availability = available;
                this.updateAvailabilityDisplay(available);
                
            } catch (error) {
                console.error('Erreur lors de la vérification de disponibilité:', error);
                BookingState.availability = false;
                this.updateAvailabilityDisplay(false);
            }
        },
        
        /**
         * Met à jour l'affichage de disponibilité
         */
        updateAvailabilityDisplay(available) {
            const availabilityElement = document.getElementById('availability');
            const bookingButton = document.getElementById('bookingButton');
            
            if (availabilityElement) {
                if (available) {
                    availabilityElement.innerHTML = `
                        <span class="badge bg-success">
                            <i class="fas fa-check-circle"></i> Disponible
                        </span>
                    `;
                } else {
                    availabilityElement.innerHTML = `
                        <span class="badge bg-danger">
                            <i class="fas fa-times-circle"></i> Indisponible
                        </span>
                    `;
                }
            }
            
            if (bookingButton) {
                bookingButton.disabled = !available;
                if (!available) {
                    bookingButton.textContent = 'Indisponible';
                } else {
                    bookingButton.textContent = 'Réserver maintenant';
                }
            }
        },
        
        /**
         * Sélectionne une méthode de paiement
         */
        selectPaymentMethod(method) {
            BookingState.paymentMethod = method;
            
            // Afficher le formulaire de paiement correspondant
            const paymentForms = document.querySelectorAll('.payment-form');
            paymentForms.forEach(form => {
                form.style.display = 'none';
            });
            
            const selectedForm = document.getElementById(`${method}Form`);
            if (selectedForm) {
                selectedForm.style.display = 'block';
            }
        },
        
        /**
         * Valide un champ
         */
        validateField(field) {
            const value = field.value.trim();
            let isValid = true;
            let message = '';
            
            // Validation spécifique au type de champ
            switch (field.type) {
                case 'email':
                    isValid = Utils.isValidEmail(value);
                    message = isValid ? '' : 'Email invalide';
                    break;
                case 'tel':
                    isValid = Utils.isValidPhone(value);
                    message = isValid ? '' : 'Numéro de téléphone invalide';
                    break;
                default:
                    if (field.hasAttribute('required') && !value) {
                        isValid = false;
                        message = 'Ce champ est obligatoire';
                    }
            }
            
            this.showFieldValidation(field, isValid, message);
            return isValid;
        },
        
        /**
         * Affiche la validation d'un champ
         */
        showFieldValidation(field, isValid, message) {
            const feedback = field.parentNode.querySelector('.invalid-feedback');
            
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
         * Valide le formulaire complet
         */
        validateForm() {
            const bookingForm = document.getElementById('bookingForm');
            if (!bookingForm) return false;
            
            const requiredFields = bookingForm.querySelectorAll('[required]');
            let isValid = true;
            
            requiredFields.forEach(field => {
                if (!this.validateField(field)) {
                    isValid = false;
                }
            });
            
            // Validation spécifique à la réservation
            if (!BookingState.availability) {
                Utils.showNotification('Ce voyage n\'est pas disponible', 'danger');
                isValid = false;
            }
            
            if (!BookingState.paymentMethod) {
                Utils.showNotification('Veuillez sélectionner une méthode de paiement', 'warning');
                isValid = false;
            }
            
            return isValid;
        },
        
        /**
         * Traite la réservation
         */
        async processBooking() {
            if (!this.validateForm()) {
                return;
            }
            
            try {
                Utils.toggleLoader(true);
                
                // Préparer les données de réservation
                const bookingData = this.prepareBookingData();
                
                // Créer la réservation
                const booking = await Utils.apiCall(`${BOOKING_CONFIG.apiBaseUrl}/bookings`, {
                    method: 'POST',
                    body: JSON.stringify(bookingData)
                });
                
                BookingState.bookingData = booking;
                
                // Traiter le paiement
                await this.processPayment(booking.id);
                
            } catch (error) {
                console.error('Erreur lors de la réservation:', error);
                Utils.showNotification('Erreur lors de la réservation', 'danger');
            } finally {
                Utils.toggleLoader(false);
            }
        },
        
        /**
         * Prépare les données de réservation
         */
        prepareBookingData() {
            const bookingForm = document.getElementById('bookingForm');
            const formData = new FormData(bookingForm);
            
            return {
                voyageId: BookingState.currentVoyage.id,
                participants: BookingState.participants,
                options: BookingState.selectedOptions.map(opt => opt.id),
                paymentMethod: BookingState.paymentMethod,
                participantDetails: this.getParticipantDetails(),
                specialRequests: formData.get('specialRequests') || ''
            };
        },
        
        /**
         * Récupère les détails des participants
         */
        getParticipantDetails() {
            const participants = [];
            
            for (let i = 1; i <= BookingState.participants; i++) {
                const participant = {
                    firstName: document.getElementById(`participant${i}FirstName`)?.value || '',
                    lastName: document.getElementById(`participant${i}LastName`)?.value || '',
                    email: document.getElementById(`participant${i}Email`)?.value || '',
                    phone: document.getElementById(`participant${i}Phone`)?.value || '',
                    birthDate: document.getElementById(`participant${i}BirthDate`)?.value || ''
                };
                
                participants.push(participant);
            }
            
            return participants;
        },
        
        /**
         * Traite le paiement
         */
        async processPayment(bookingId) {
            try {
                switch (BookingState.paymentMethod) {
                    case 'stripe':
                        await this.processStripePayment(bookingId);
                        break;
                    case 'paypal':
                        await this.processPayPalPayment(bookingId);
                        break;
                    default:
                        throw new Error('Méthode de paiement non supportée');
                }
            } catch (error) {
                console.error('Erreur lors du paiement:', error);
                Utils.showNotification('Erreur lors du paiement', 'danger');
                throw error;
            }
        },
        
        /**
         * Traite le paiement Stripe
         */
        async processStripePayment(bookingId) {
            // Créer l'intention de paiement
            const paymentIntent = await Utils.apiCall(`${BOOKING_CONFIG.apiBaseUrl}/payments/stripe/create-intent`, {
                method: 'POST',
                body: JSON.stringify({
                    bookingId,
                    amount: BookingState.totalPrice * 100, // Stripe utilise les cents
                    currency: 'eur'
                })
            });
            
            // Confirmer le paiement avec Stripe.js
            if (typeof Stripe !== 'undefined') {
                const stripe = Stripe('pk_test_...'); // Clé publique Stripe
                
                const { error } = await stripe.confirmCardPayment(paymentIntent.client_secret, {
                    payment_method: {
                        card: elements.getElement('card-number'),
                        billing_details: {
                            name: document.getElementById('cardName').value
                        }
                    }
                });
                
                if (error) {
                    throw new Error(error.message);
                }
                
                this.showBookingConfirmation();
            } else {
                throw new Error('Stripe.js non chargé');
            }
        },
        
        /**
         * Traite le paiement PayPal
         */
        async processPayPalPayment(bookingId) {
            // Créer le paiement PayPal
            const paypalPayment = await Utils.apiCall(`${BOOKING_CONFIG.apiBaseUrl}/payments/paypal/create`, {
                method: 'POST',
                body: JSON.stringify({
                    bookingId,
                    amount: BookingState.totalPrice,
                    currency: 'EUR',
                    returnUrl: `${window.location.origin}/booking/success`,
                    cancelUrl: `${window.location.origin}/booking/cancel`
                })
            });
            
            // Rediriger vers PayPal
            window.location.href = paypalPayment.approvalUrl;
        },
        
        /**
         * Affiche la confirmation de réservation
         */
        showBookingConfirmation() {
            const confirmationModal = document.getElementById('bookingConfirmationModal');
            if (confirmationModal) {
                const modal = new bootstrap.Modal(confirmationModal);
                
                // Mettre à jour les détails de confirmation
                this.updateConfirmationDetails();
                
                modal.show();
                
                // Redirection automatique après timeout
                setTimeout(() => {
                    window.location.href = `/booking/confirmation/${BookingState.bookingData.id}`;
                }, BOOKING_CONFIG.confirmationTimeout);
            }
        },
        
        /**
         * Met à jour les détails de confirmation
         */
        updateConfirmationDetails() {
            const confirmationDetails = document.getElementById('confirmationDetails');
            if (!confirmationDetails || !BookingState.bookingData) return;
            
            confirmationDetails.innerHTML = `
                <div class="text-center mb-4">
                    <i class="fas fa-check-circle text-success fa-4x mb-3"></i>
                    <h4>Réservation confirmée!</h4>
                    <p class="text-muted">Votre réservation a été enregistrée avec succès</p>
                </div>
                <div class="booking-details">
                    <h6>Détails de la réservation</h6>
                    <div class="row">
                        <div class="col-md-6">
                            <p><strong>Référence:</strong> ${BookingState.bookingData.reference}</p>
                            <p><strong>Voyage:</strong> ${BookingState.currentVoyage.title}</p>
                            <p><strong>Participants:</strong> ${BookingState.participants}</p>
                        </div>
                        <div class="col-md-6">
                            <p><strong>Total payé:</strong> ${Utils.formatPrice(BookingState.totalPrice)}</p>
                            <p><strong>Méthode de paiement:</strong> ${BookingState.paymentMethod}</p>
                            <p><strong>Date:</strong> ${Utils.formatDate(new Date())}</p>
                        </div>
                    </div>
                </div>
                <div class="text-center mt-4">
                    <p class="text-muted">Vous serez redirigé automatiquement vers votre page de réservation...</p>
                </div>
            `;
        }
    };
    
    // ===== INITIALISATION =====
    document.addEventListener('DOMContentLoaded', function() {
        BookingManager.init();
        console.log('Gestionnaire de réservation initialisé');
    });
    
    // ===== EXPORTATION =====
    window.BookingManager = BookingManager;
    
})();
