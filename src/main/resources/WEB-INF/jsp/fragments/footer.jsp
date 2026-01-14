<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<footer class="bg-dark text-white py-5">
    <div class="container">
        <div class="row">
            <!-- Company Info -->
            <div class="col-lg-4 col-md-6 mb-4">
                <h5 class="mb-3">
                    <i class="fas fa-globe-americas me-2"></i>VoyageConnect
                </h5>
                <p class="text-muted">Votre partenaire de confiance pour des voyages inoubliables à travers le monde. Découvrez des destinations exceptionnelles avec nos services complets.</p>
                <div class="social-links">
                    <a href="#" class="text-white me-3"><i class="fab fa-facebook fa-lg"></i></a>
                    <a href="#" class="text-white me-3"><i class="fab fa-twitter fa-lg"></i></a>
                    <a href="#" class="text-white me-3"><i class="fab fa-instagram fa-lg"></i></a>
                    <a href="#" class="text-white me-3"><i class="fab fa-linkedin fa-lg"></i></a>
                    <a href="#" class="text-white"><i class="fab fa-youtube fa-lg"></i></a>
                </div>
            </div>
            
            <!-- Quick Links -->
            <div class="col-lg-2 col-md-6 mb-4">
                <h6 class="mb-3">Liens Rapides</h6>
                <ul class="list-unstyled">
                    <li class="mb-2"><a href="<c:url value='/'/>" class="text-muted text-decoration-none">Accueil</a></li>
                    <li class="mb-2"><a href="<c:url value='/search/voyages'/>" class="text-muted text-decoration-none">Voyages</a></li>
                    <li class="mb-2"><a href="<c:url value='/search/destinations'/>" class="text-muted text-decoration-none">Destinations</a></li>
                    <li class="mb-2"><a href="<c:url value='/about'/>" class="text-muted text-decoration-none">À propos</a></li>
                    <li class="mb-2"><a href="<c:url value='/contact'/>" class="text-muted text-decoration-none">Contact</a></li>
                </ul>
            </div>
            
            <!-- Services -->
            <div class="col-lg-3 col-md-6 mb-4">
                <h6 class="mb-3">Services</h6>
                <ul class="list-unstyled">
                    <li class="mb-2"><a href="<c:url value='/search/voyages'/>" class="text-muted text-decoration-none">Voyages organisés</a></li>
                    <li class="mb-2"><a href="<c:url value='/search/hotels'/>" class="text-muted text-decoration-none">Réservation d'hôtels</a></li>
                    <li class="mb-2"><a href="<c:url value='/search/flights'/>" class="text-muted text-decoration-none">Billets d'avion</a></li>
                    <li class="mb-2"><a href="<c:url value='/insurance'/>" class="text-muted text-decoration-none">Assurance voyage</a></li>
                    <li class="mb-2"><a href="<c:url value='/transfers'/>" class="text-muted text-decoration-none">Transferts</a></li>
                </ul>
            </div>
            
            <!-- Contact Info -->
            <div class="col-lg-3 col-md-6 mb-4">
                <h6 class="mb-3">Contact</h6>
                <ul class="list-unstyled text-muted">
                    <li class="mb-2">
                        <i class="fas fa-map-marker-alt me-2"></i>
                        123 Avenue des Voyageurs, 75001 Paris, France
                    </li>
                    <li class="mb-2">
                        <i class="fas fa-phone me-2"></i>
                        +33 1 23 45 67 89
                    </li>
                    <li class="mb-2">
                        <i class="fas fa-envelope me-2"></i>
                        contact@voyageconnect.com
                    </li>
                    <li class="mb-2">
                        <i class="fas fa-clock me-2"></i>
                        Lun-Ven: 9h-18h, Sam: 10h-16h
                    </li>
                </ul>
            </div>
        </div>
        
        <hr class="my-4 bg-secondary">
        
        <!-- Bottom Footer -->
        <div class="row">
            <div class="col-md-6">
                <p class="text-muted small mb-0">
                    &copy; 2024 VoyageConnect. Tous droits réservés.
                </p>
            </div>
            <div class="col-md-6">
                <div class="text-md-end">
                    <a href="<c:url value='/terms'/>" class="text-muted text-decoration-none me-3 small">Conditions générales</a>
                    <a href="<c:url value='/privacy'/>" class="text-muted text-decoration-none me-3 small">Confidentialité</a>
                    <a href="<c:url value='/faq'/>" class="text-muted text-decoration-none me-3 small">FAQ</a>
                    <a href="<c:url value='/cookies'/>" class="text-muted text-decoration-none small">Cookies</a>
                </div>
            </div>
        </div>
    </div>
</footer>

<!-- Back to Top Button -->
<button id="backToTop" class="btn btn-primary position-fixed bottom-0 end-0 m-3" style="display: none;">
    <i class="fas fa-arrow-up"></i>
</button>

<!-- Newsletter Modal -->
<div class="modal fade" id="newsletterModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title">Newsletter VoyageConnect</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
                <p>Inscrivez-vous pour recevoir nos meilleures offres et actualités voyage.</p>
                <form>
                    <div class="mb-3">
                        <label for="newsletterEmail" class="form-label">Email</label>
                        <input type="email" class="form-control" id="newsletterEmail" required>
                    </div>
                    <div class="mb-3">
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" id="newsletterOffers">
                            <label class="form-check-label" for="newsletterOffers">
                                Je souhaite recevoir des offres personnalisées
                            </label>
                        </div>
                    </div>
                </form>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Fermer</button>
                <button type="button" class="btn btn-primary">S'inscrire</button>
            </div>
        </div>
    </div>
</div>
