<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${voyage.title} - VoyageConnect</title>
    <meta name="description" content="${voyage.description}">
    
    <!-- CSRF Token -->
    <meta name="_csrf" content="${_csrf.token}"/>
    <meta name="_csrf_header" content="${_csrf.headerName}"/>
    
    <!-- Bootstrap CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Font Awesome -->
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
    <!-- Custom CSS -->
    <link href="<c:url value='/static/css/main.css'/>" rel="stylesheet">
</head>
<body>
    <!-- Header -->
    <header>
        <jsp:include page="../fragments/header.jsp"/>
    </header>

    <!-- Breadcrumb -->
    <nav aria-label="Breadcrumb" class="bg-light py-2">
        <div class="container">
            <ol class="breadcrumb mb-0">
                <li class="breadcrumb-item"><a href="<c:url value='/'/>">Accueil</a></li>
                <li class="breadcrumb-item"><a href="<c:url value='/search/voyages'/>">Voyages</a></li>
                <li class="breadcrumb-item"><a href="<c:url value='/search/destinations'/>">${voyage.destination.country}</a></li>
                <li class="breadcrumb-item active" aria-current="page">${voyage.title}</li>
            </ol>
        </div>
    </nav>

    <!-- Voyage Details -->
    <section class="py-5">
        <div class="container">
            <div class="row">
                <!-- Main Content -->
                <div class="col-lg-8">
                    <!-- Gallery -->
                    <div class="mb-4">
                        <div class="position-relative">
                            <img src="${voyage.imageUrl}" class="img-fluid rounded w-100" alt="${voyage.title}" style="max-height: 500px; object-fit: cover;">
                            <c:if test="${voyage.hasDiscount}">
                                <span class="badge bg-danger position-absolute top-0 start-0 m-3 fs-6">
                                    <i class="fas fa-fire"></i> -<fmt:formatNumber value="${voyage.discountPercentage}" maxFractionDigits="0"/>%
                                </span>
                            </c:if>
                            <c:if test="${voyage.isFeatured}">
                                <span class="badge bg-warning position-absolute top-0 end-0 m-3 fs-6">
                                    <i class="fas fa-star"></i> Vedette
                                </span>
                            </c:if>
                        </div>
                        
                        <!-- Thumbnail Gallery -->
                        <div class="row mt-3">
                            <div class="col-3">
                                <img src="${voyage.imageUrl}" class="img-fluid rounded thumbnail" alt="Thumbnail 1">
                            </div>
                            <div class="col-3">
                                <img src="${voyage.imageUrl}" class="img-fluid rounded thumbnail" alt="Thumbnail 2">
                            </div>
                            <div class="col-3">
                                <img src="${voyage.imageUrl}" class="img-fluid rounded thumbnail" alt="Thumbnail 3">
                            </div>
                            <div class="col-3">
                                <img src="${voyage.imageUrl}" class="img-fluid rounded thumbnail" alt="Thumbnail 4">
                            </div>
                        </div>
                    </div>

                    <!-- Title and Basic Info -->
                    <div class="mb-4">
                        <h1 class="display-5 fw-bold mb-3">${voyage.title}</h1>
                        <div class="d-flex flex-wrap align-items-center gap-3 mb-3">
                            <span class="badge bg-info fs-6">
                                <i class="fas fa-map-marker-alt"></i> ${voyage.destination.city}, ${voyage.destination.country}
                            </span>
                            <span class="badge bg-secondary fs-6">
                                <i class="fas fa-signal"></i> ${voyage.difficultyLevel}
                            </span>
                            <span class="badge bg-primary fs-6">
                                <i class="fas fa-calendar"></i> ${voyage.durationDays} jours
                            </span>
                            <c:if test="${voyage.rating != null}">
                                <span class="badge bg-warning fs-6">
                                    <i class="fas fa-star"></i> ${voyage.rating} (${voyage.reviewCount} avis)
                                </span>
                            </c:if>
                        </div>
                        
                        <!-- Dates and Price -->
                        <div class="row mb-3">
                            <div class="col-md-6">
                                <div class="card bg-light">
                                    <div class="card-body">
                                        <h6 class="card-title text-muted">Date de départ</h6>
                                        <p class="card-text fs-5">
                                            <i class="fas fa-calendar-alt me-2"></i>
                                            <fmt:formatDate value="${voyage.startDate}" pattern="dd MMMM yyyy"/>
                                        </p>
                                    </div>
                                </div>
                            </div>
                            <div class="col-md-6">
                                <div class="card bg-light">
                                    <div class="card-body">
                                        <h6 class="card-title text-muted">Date de retour</h6>
                                        <p class="card-text fs-5">
                                            <i class="fas fa-calendar-alt me-2"></i>
                                            <fmt:formatDate value="${voyage.endDate}" pattern="dd MMMM yyyy"/>
                                        </p>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Description -->
                    <div class="mb-5">
                        <h3 class="mb-3">Description</h3>
                        <p class="lead">${voyage.description}</p>
                        <p>${voyage.description}</p>
                    </div>

                    <!-- Included/Excluded Services -->
                    <div class="row mb-5">
                        <div class="col-md-6">
                            <h4 class="mb-3 text-success">
                                <i class="fas fa-check-circle me-2"></i>Inclus
                            </h4>
                            <ul class="list-unstyled">
                                <c:forTokens items="${voyage.includedServices}" delims="," var="service">
                                    <li class="mb-2">
                                        <i class="fas fa-check text-success me-2"></i>
                                        ${service}
                                    </li>
                                </c:forTokens>
                            </ul>
                        </div>
                        <div class="col-md-6">
                            <h4 class="mb-3 text-danger">
                                <i class="fas fa-times-circle me-2"></i>Non inclus
                            </h4>
                            <ul class="list-unstyled">
                                <c:forTokens items="${voyage.excludedServices}" delims="," var="service">
                                    <li class="mb-2">
                                        <i class="fas fa-times text-danger me-2"></i>
                                        ${service}
                                    </li>
                                </c:forTokens>
                            </ul>
                        </div>
                    </div>

                    <!-- Itinerary Preview -->
                    <div class="mb-5">
                        <h3 class="mb-3">Programme</h3>
                        <div class="accordion" id="itineraryAccordion">
                            <div class="accordion-item">
                                <h2 class="accordion-header">
                                    <button class="accordion-button" type="button" data-bs-toggle="collapse" data-bs-target="#day1">
                                        Jour 1 - Arrivée et installation
                                    </button>
                                </h2>
                                <div id="day1" class="accordion-collapse collapse show" data-bs-parent="#itineraryAccordion">
                                    <div class="accordion-body">
                                        Arrivée à destination, transfert vers l'hôtel, installation et briefing sur le programme.
                                    </div>
                                </div>
                            </div>
                            <div class="accordion-item">
                                <h2 class="accordion-header">
                                    <button class="accordion-button collapsed" type="button" data-bs-toggle="collapse" data-bs-target="#day2">
                                        Jour 2 - Découverte
                                    </button>
                                </h2>
                                <div id="day2" class="accordion-collapse collapse" data-bs-parent="#itineraryAccordion">
                                    <div class="accordion-body">
                                        Journée dédiée à la découverte des principaux sites touristiques avec guide local.
                                    </div>
                                </div>
                            </div>
                            <div class="accordion-item">
                                <h2 class="accordion-header">
                                    <button class="accordion-button collapsed" type="button" data-bs-toggle="collapse" data-bs-target="#lastDay">
                                        Dernier jour - Départ
                                    </button>
                                </h2>
                                <div id="lastDay" class="accordion-collapse collapse" data-bs-parent="#itineraryAccordion">
                                    <div class="accordion-body">
                                        Dernier petit-déjeuner, temps libre pour les derniers achats, transfert vers l'aéroport.
                                    </div>
                                </div>
                            </div>
                        </div>
                        <div class="text-center mt-3">
                            <a href="#" class="btn btn-outline-primary">Voir le programme complet</a>
                        </div>
                    </div>

                    <!-- Reviews Preview -->
                    <div class="mb-5">
                        <h3 class="mb-3">Avis des voyageurs</h3>
                        <div class="row">
                            <div class="col-md-4">
                                <div class="card">
                                    <div class="card-body">
                                        <div class="d-flex align-items-center mb-2">
                                            <div class="text-warning me-2">
                                                <i class="fas fa-star"></i>
                                                <i class="fas fa-star"></i>
                                                <i class="fas fa-star"></i>
                                                <i class="fas fa-star"></i>
                                                <i class="fas fa-star"></i>
                                            </div>
                                            <small class="text-muted">Il y a 2 jours</small>
                                        </div>
                                        <p class="card-text">"Voyage magnifique, organisation parfaite!"</p>
                                        <footer class="blockquote-footer mb-0">Marie D.</footer>
                                    </div>
                                </div>
                            </div>
                            <div class="col-md-4">
                                <div class="card">
                                    <div class="card-body">
                                        <div class="d-flex align-items-center mb-2">
                                            <div class="text-warning me-2">
                                                <i class="fas fa-star"></i>
                                                <i class="fas fa-star"></i>
                                                <i class="fas fa-star"></i>
                                                <i class="fas fa-star"></i>
                                                <i class="far fa-star"></i>
                                            </div>
                                            <small class="text-muted">Il y a 1 semaine</small>
                                        </div>
                                        <p class="card-text">"Expérience inoubliable, à recommander!"</p>
                                        <footer class="blockquote-footer mb-0">Jean P.</footer>
                                    </div>
                                </div>
                            </div>
                            <div class="col-md-4">
                                <div class="card">
                                    <div class="card-body">
                                        <div class="d-flex align-items-center mb-2">
                                            <div class="text-warning me-2">
                                                <i class="fas fa-star"></i>
                                                <i class="fas fa-star"></i>
                                                <i class="fas fa-star"></i>
                                                <i class="fas fa-star"></i>
                                                <i class="fas fa-star"></i>
                                            </div>
                                            <small class="text-muted">Il y a 2 semaines</small>
                                        </div>
                                        <p class="card-text">"Guide excellent, paysages magnifiques!"</p>
                                        <footer class="blockquote-footer mb-0">Sophie L.</footer>
                                    </div>
                                </div>
                            </div>
                        </div>
                        <div class="text-center mt-3">
                            <a href="#" class="btn btn-outline-primary">Voir tous les avis</a>
                        </div>
                    </div>
                </div>

                <!-- Sidebar -->
                <div class="col-lg-4">
                    <!-- Booking Card -->
                    <div class="card sticky-top" style="top: 80px;">
                        <div class="card-header bg-primary text-white">
                            <h5 class="mb-0">Réservation</h5>
                        </div>
                        <div class="card-body">
                            <!-- Price -->
                            <div class="text-center mb-4">
                                <c:if test="${voyage.hasDiscount}">
                                    <span class="text-decoration-line-through text-muted">
                                        <fmt:formatNumber value="${voyage.originalPrice}" type="currency" currencyCode="EUR"/>
                                    </span>
                                    <br>
                                </c:if>
                                <span class="display-6 text-primary fw-bold">
                                    <fmt:formatNumber value="${voyage.price}" type="currency" currencyCode="EUR"/>
                                </span>
                                <small class="text-muted">/personne</small>
                                <c:if test="${voyage.hasDiscount}">
                                    <div class="text-danger">
                                        <i class="fas fa-tag"></i> Économisez <fmt:formatNumber value="${voyage.originalPrice - voyage.price}" type="currency" currencyCode="EUR"/>
                                    </div>
                                </c:if>
                            </div>

                            <!-- Participants -->
                            <div class="mb-3">
                                <label for="participants" class="form-label">Nombre de participants</label>
                                <select class="form-select" id="participants" onchange="updatePrice()">
                                    <option value="1">1 personne</option>
                                    <option value="2">2 personnes</option>
                                    <option value="3">3 personnes</option>
                                    <option value="4">4 personnes</option>
                                    <option value="5">5 personnes</option>
                                    <option value="6">6 personnes</option>
                                </select>
                            </div>

                            <!-- Availability Check -->
                            <div class="mb-3">
                                <div class="d-flex justify-content-between align-items-center">
                                    <span>Places disponibles</span>
                                    <span class="badge bg-success" id="availability">
                                        <i class="fas fa-check-circle"></i> Disponible
                                    </span>
                                </div>
                                <div class="progress mt-2" style="height: 5px;">
                                    <div class="progress-bar bg-success" style="width: 70%"></div>
                                </div>
                            </div>

                            <!-- Total Price -->
                            <div class="mb-4 p-3 bg-light rounded">
                                <div class="d-flex justify-content-between align-items-center">
                                    <span class="fw-bold">Total:</span>
                                    <span class="h5 text-primary mb-0" id="totalPrice">
                                        <fmt:formatNumber value="${voyage.price}" type="currency" currencyCode="EUR"/>
                                    </span>
                                </div>
                            </div>

                            <!-- Action Buttons -->
                            <sec:authorize access="isAnonymous()">
                                <div class="d-grid gap-2 mb-3">
                                    <a href="<c:url value='/auth/login'/>" class="btn btn-primary">
                                        <i class="fas fa-sign-in-alt me-2"></i>Connectez-vous pour réserver
                                    </a>
                                    <button class="btn btn-outline-primary" onclick="addToFavorites(${voyage.id})">
                                        <i class="fas fa-heart me-2"></i>Ajouter aux favoris
                                    </button>
                                </div>
                            </sec:authorize>

                            <sec:authorize access="isAuthenticated()">
                                <div class="d-grid gap-2 mb-3">
                                    <button class="btn btn-primary btn-lg" onclick="bookNow(${voyage.id})">
                                        <i class="fas fa-ticket-alt me-2"></i>Réserver maintenant
                                    </button>
                                    <button class="btn btn-outline-primary" onclick="addToCart(${voyage.id})">
                                        <i class="fas fa-shopping-cart me-2"></i>Ajouter au panier
                                    </button>
                                    <button class="btn btn-outline-secondary" onclick="addToFavorites(${voyage.id})">
                                        <i class="fas fa-heart me-2"></i>Ajouter aux favoris
                                    </button>
                                </div>
                            </sec:authorize>

                            <!-- Contact -->
                            <div class="text-center">
                                <small class="text-muted">
                                    <i class="fas fa-phone me-1"></i> Besoin d'aide? 
                                    <a href="<c:url value='/contact'/>">Contactez-nous</a>
                                </small>
                            </div>
                        </div>
                    </div>

                    <!-- Features -->
                    <div class="card mt-4">
                        <div class="card-body">
                            <h6 class="card-title mb-3">Caractéristiques</h6>
                            <div class="row g-2">
                                <c:if test="${voyage.guideIncluded}">
                                    <div class="col-6">
                                        <span class="badge bg-light text-dark">
                                            <i class="fas fa-user-tie me-1"></i> Guide
                                        </span>
                                    </div>
                                </c:if>
                                <c:if test="${voyage.insuranceIncluded}">
                                    <div class="col-6">
                                        <span class="badge bg-light text-dark">
                                            <i class="fas fa-shield-alt me-1"></i> Assurance
                                        </span>
                                    </div>
                                </c:if>
                                <c:if test="${voyage.transportIncluded}">
                                    <div class="col-6">
                                        <span class="badge bg-light text-dark">
                                            <i class="fas fa-bus me-1"></i> Transport
                                        </span>
                                    </div>
                                </c:if>
                                <c:if test="${voyage.mealsIncluded}">
                                    <div class="col-6">
                                        <span class="badge bg-light text-dark">
                                            <i class="fas fa-utensils me-1"></i> Repas
                                        </span>
                                    </div>
                                </c:if>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <!-- Similar Voyages -->
    <c:if test="${not empty similarVoyages}">
        <section class="py-5 bg-light">
            <div class="container">
                <h3 class="mb-4">Voyages similaires</h3>
                <div class="row">
                    <c:forEach items="${similarVoyages}" var="similarVoyage">
                        <div class="col-lg-3 col-md-6 mb-4">
                            <div class="card h-100">
                                <img src="${similarVoyage.imageUrl}" class="card-img-top" alt="${similarVoyage.title}">
                                <div class="card-body">
                                    <h6 class="card-title">${similarVoyage.title}</h6>
                                    <p class="card-text small text-muted">
                                        <i class="fas fa-map-marker-alt"></i> ${similarVoyage.destination.city}
                                    </p>
                                    <div class="d-flex justify-content-between align-items-center">
                                        <span class="text-primary fw-bold">
                                            <fmt:formatNumber value="${similarVoyage.price}" type="currency" currencyCode="EUR"/>
                                        </span>
                                        <a href="<c:url value='/details/voyage/${similarVoyage.id}'/>" class="btn btn-sm btn-outline-primary">
                                            Voir
                                        </a>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </section>
    </c:if>

    <!-- Footer -->
    <footer>
        <jsp:include page="../fragments/footer.jsp"/>
    </footer>

    <!-- Scripts -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="<c:url value='/static/js/csrf.js'/>"></script>
    
    <script>
        const basePrice = ${voyage.price};
        
        function updatePrice() {
            const participants = document.getElementById('participants').value;
            const totalPrice = basePrice * participants;
            document.getElementById('totalPrice').textContent = 
                new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'EUR' }).format(totalPrice);
        }
        
        function bookNow(voyageId) {
            const participants = document.getElementById('participants').value;
            window.location.href = '<c:url value="/booking/voyage/"/>' + voyageId + '?participants=' + participants;
        }
        
        function addToCart(voyageId) {
            const participants = document.getElementById('participants').value;
            // TODO: Implémenter l'ajout au panier
            console.log('Ajouter au panier:', voyageId, 'participants:', participants);
        }
        
        function addToFavorites(voyageId) {
            // TODO: Implémenter l'ajout aux favoris
            console.log('Ajouter aux favoris:', voyageId);
        }
        
        // Gallery functionality
        document.querySelectorAll('.thumbnail').forEach(thumb => {
            thumb.addEventListener('click', function() {
                const mainImage = document.querySelector('.img-fluid.rounded.w-100');
                mainImage.src = this.src;
            });
        });
    </script>
</body>
</html>
