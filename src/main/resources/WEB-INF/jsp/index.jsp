<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>VoyageConnect - Agence de Voyage</title>
    <meta name="description" content="Découvrez nos voyages, hôtels et vols vers les plus belles destinations du monde">
    <meta name="keywords" content="voyage, hôtel, vol, destination, agence de voyage">
    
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
        <jsp:include page="fragments/header.jsp"/>
    </header>

    <!-- Hero Section -->
    <section class="hero-section">
        <div class="container">
            <div class="row align-items-center">
                <div class="col-lg-6">
                    <div class="hero-content">
                        <h1 class="display-4 fw-bold text-white mb-4">Découvrez le Monde avec VoyageConnect</h1>
                        <p class="lead text-white mb-4">Explorez des destinations exceptionnelles, réservez des hôtels de luxe et trouvez les meilleurs vols pour votre prochaine aventure.</p>
                        
                        <!-- Quick Search -->
                        <form class="quick-search-form bg-white p-4 rounded shadow-lg" action="<c:url value='/search/voyages'/>" method="GET">
                            <div class="row g-3">
                                <div class="col-md-4">
                                    <label for="destination" class="form-label">Destination</label>
                                    <input type="text" class="form-control" id="destination" name="q" placeholder="Où voulez-vous aller ?">
                                </div>
                                <div class="col-md-3">
                                    <label for="date" class="form-label">Date</label>
                                    <input type="date" class="form-control" id="date" name="date">
                                </div>
                                <div class="col-md-3">
                                    <label for="duration" class="form-label">Durée</label>
                                    <select class="form-select" id="duration" name="duration">
                                        <option value="">Toutes durées</option>
                                        <option value="3">3 jours</option>
                                        <option value="7">1 semaine</option>
                                        <option value="14">2 semaines</option>
                                        <option value="21">3 semaines</option>
                                    </select>
                                </div>
                                <div class="col-md-2">
                                    <label class="form-label d-block">&nbsp;</label>
                                    <button type="submit" class="btn btn-primary w-100">
                                        <i class="fas fa-search"></i> Rechercher
                                    </button>
                                </div>
                            </div>
                        </form>
                    </div>
                </div>
                <div class="col-lg-6">
                    <div class="hero-image text-center">
                        <img src="<c:url value='/static/images/hero-travel.jpg'/>" alt="Voyage" class="img-fluid rounded">
                    </div>
                </div>
            </div>
        </div>
    </section>

    <!-- Featured Voyages -->
    <section class="py-5">
        <div class="container">
            <div class="row mb-4">
                <div class="col-12">
                    <h2 class="section-title">Voyages en Vedette</h2>
                    <p class="text-muted">Nos sélections de voyages exceptionnels</p>
                </div>
            </div>
            
            <div class="row">
                <c:forEach items="${featuredVoyages}" var="voyage">
                    <div class="col-lg-4 col-md-6 mb-4">
                        <div class="card h-100 voyage-card">
                            <div class="position-relative">
                                <img src="${voyage.imageUrl}" class="card-img-top" alt="${voyage.title}">
                                <c:if test="${voyage.hasDiscount}">
                                    <span class="badge bg-danger position-absolute top-0 start-0 m-2">
                                        -<fmt:formatNumber value="${voyage.discountPercentage}" maxFractionDigits="0"/>%
                                    </span>
                                </c:if>
                                <c:if test="${voyage.isFeatured}">
                                    <span class="badge bg-warning position-absolute top-0 end-0 m-2">
                                        <i class="fas fa-star"></i> Vedette
                                    </span>
                                </c:if>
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
                                            <c:if test="${voyage.hasDiscount}">
                                                <span class="text-decoration-line-through text-muted small">
                                                    <fmt:formatNumber value="${voyage.originalPrice}" type="currency" currencyCode="EUR"/>
                                                </span>
                                            </c:if>
                                            <span class="h5 text-primary mb-0">
                                                <fmt:formatNumber value="${voyage.price}" type="currency" currencyCode="EUR"/>
                                            </span>
                                            <small class="text-muted">/pers</small>
                                        </div>
                                        <a href="<c:url value='/details/voyage/${voyage.id}'/>" class="btn btn-outline-primary btn-sm">
                                            Voir détails
                                        </a>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
            
            <div class="text-center mt-4">
                <a href="<c:url value='/search/voyages'/>" class="btn btn-primary">
                    Voir tous les voyages <i class="fas fa-arrow-right"></i>
                </a>
            </div>
        </div>
    </section>

    <!-- Popular Destinations -->
    <section class="py-5 bg-light">
        <div class="container">
            <div class="row mb-4">
                <div class="col-12">
                    <h2 class="section-title">Destinations Populaires</h2>
                    <p class="text-muted">Explorez nos destinations les plus appréciées</p>
                </div>
            </div>
            
            <div class="row">
                <c:forEach items="${popularDestinations}" var="destination">
                    <div class="col-lg-4 col-md-6 mb-4">
                        <div class="card destination-card h-100">
                            <img src="${destination.imageUrl}" class="card-img-top" alt="${destination.city}">
                            <div class="card-img-overlay d-flex flex-column justify-content-end">
                                <div class="bg-dark bg-opacity-75 text-white p-3 rounded">
                                    <h5 class="card-title mb-1">${destination.city}</h5>
                                    <p class="card-text small mb-0">${destination.country}</p>
                                </div>
                            </div>
                            <div class="card-body">
                                <p class="card-text small">${destination.description}</p>
                                <a href="<c:url value='/details/destination/${destination.id}'/>" class="btn btn-sm btn-outline-primary">
                                    Explorer <i class="fas fa-arrow-right"></i>
                                </a>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </div>
    </section>

    <!-- Special Offers -->
    <c:if test="${not empty discountVoyages}">
        <section class="py-5">
            <div class="container">
                <div class="row mb-4">
                    <div class="col-12">
                        <h2 class="section-title">Offres Spéciales</h2>
                        <p class="text-muted">Profitez de nos promotions exceptionnelles</p>
                    </div>
                </div>
                
                <div class="row">
                    <c:forEach items="${discountVoyages}" var="voyage" varStatus="status">
                        <c:if test="${status.index < 3}">
                            <div class="col-lg-4 col-md-6 mb-4">
                                <div class="card h-100 border-danger">
                                    <div class="position-relative">
                                        <img src="${voyage.imageUrl}" class="card-img-top" alt="${voyage.title}">
                                        <span class="badge bg-danger position-absolute top-0 start-0 m-2">
                                            <i class="fas fa-fire"></i> Promotion
                                        </span>
                                    </div>
                                    <div class="card-body">
                                        <h5 class="card-title">${voyage.title}</h5>
                                        <p class="card-text text-muted small">
                                            <i class="fas fa-map-marker-alt"></i> ${voyage.destination.city}
                                        </p>
                                        <div class="d-flex justify-content-between align-items-center">
                                            <div>
                                                <span class="text-decoration-line-through text-muted small">
                                                    <fmt:formatNumber value="${voyage.originalPrice}" type="currency" currencyCode="EUR"/>
                                                </span>
                                                <span class="h5 text-danger ms-2">
                                                    <fmt:formatNumber value="${voyage.price}" type="currency" currencyCode="EUR"/>
                                                </span>
                                            </div>
                                            <span class="badge bg-danger">
                                                -<fmt:formatNumber value="${voyage.discountPercentage}" maxFractionDigits="0"/>%
                                            </span>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </c:if>
                    </c:forEach>
                </div>
            </div>
        </section>
    </c:if>

    <!-- Features -->
    <section class="py-5 bg-light">
        <div class="container">
            <div class="row">
                <div class="col-lg-3 col-md-6 mb-4">
                    <div class="text-center">
                        <div class="feature-icon mb-3">
                            <i class="fas fa-globe fa-3x text-primary"></i>
                        </div>
                        <h5>Destinations Mondiales</h5>
                        <p class="text-muted">Plus de 50 destinations à travers le monde</p>
                    </div>
                </div>
                <div class="col-lg-3 col-md-6 mb-4">
                    <div class="text-center">
                        <div class="feature-icon mb-3">
                            <i class="fas fa-shield-alt fa-3x text-success"></i>
                        </div>
                        <h5>Paiement Sécurisé</h5>
                        <p class="text-muted">Transactions 100% sécurisées</p>
                    </div>
                </div>
                <div class="col-lg-3 col-md-6 mb-4">
                    <div class="text-center">
                        <div class="feature-icon mb-3">
                            <i class="fas fa-headset fa-3x text-info"></i>
                        </div>
                        <h5>Support 24/7</h5>
                        <p class="text-muted">Assistance client disponible en permanence</p>
                    </div>
                </div>
                <div class="col-lg-3 col-md-6 mb-4">
                    <div class="text-center">
                        <div class="feature-icon mb-3">
                            <i class="fas fa-award fa-3x text-warning"></i>
                        </div>
                        <h5>Meilleur Prix</h5>
                        <p class="text-muted">Garantie du meilleur prix du marché</p>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <!-- Newsletter -->
    <section class="py-5 bg-primary text-white">
        <div class="container">
            <div class="row">
                <div class="col-lg-8 mx-auto text-center">
                    <h3>Inscrivez-vous à notre newsletter</h3>
                    <p class="mb-4">Recevez nos meilleures offres et destinations en avant-première</p>
                    <form class="row g-3 justify-content-center">
                        <div class="col-md-6">
                            <input type="email" class="form-control" placeholder="Votre email">
                        </div>
                        <div class="col-md-3">
                            <button type="submit" class="btn btn-light w-100">S'inscrire</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </section>

    <!-- Footer -->
    <footer>
        <jsp:include page="fragments/footer.jsp"/>
    </footer>

    <!-- Scripts -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="<c:url value='/static/js/csrf.js'/>"></script>
    <script src="<c:url value='/static/js/main.js'/>"></script>
</body>
</html>
