<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Recherche de Voyages - VoyageConnect</title>
    <meta name="description" content="Recherchez et trouvez votre voyage parfait parmi nos destinations exceptionnelles">
    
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

    <!-- Search Hero Section -->
    <section class="bg-primary text-white py-4">
        <div class="container">
            <div class="row">
                <div class="col-12">
                    <h1 class="mb-3">Recherche de Voyages</h1>
                    <p class="mb-0">Trouvez le voyage parfait parmi nos ${totalResults} destinations</p>
                </div>
            </div>
        </div>
    </section>

    <!-- Search Filters and Results -->
    <section class="py-5">
        <div class="container">
            <div class="row">
                <!-- Filters Sidebar -->
                <div class="col-lg-3 col-md-4">
                    <div class="sticky-top" style="top: 80px;">
                        <div class="card mb-4">
                            <div class="card-header">
                                <h5 class="mb-0">
                                    <i class="fas fa-filter me-2"></i>Filtres
                                </h5>
                            </div>
                            <div class="card-body">
                                <form id="filterForm" action="<c:url value='/search/voyages'/>" method="GET">
                                    <!-- Search Query -->
                                    <div class="mb-3">
                                        <label for="searchQuery" class="form-label">Recherche</label>
                                        <input type="text" class="form-control" id="searchQuery" name="q" 
                                               value="${query}" placeholder="Mot-clé...">
                                    </div>
                                    
                                    <!-- Destination -->
                                    <div class="mb-3">
                                        <label for="destination" class="form-label">Destination</label>
                                        <select class="form-select" id="destination" name="destination">
                                            <option value="">Toutes les destinations</option>
                                            <c:forEach items="${destinations}" var="dest">
                                                <option value="${dest.id}" ${selectedDestination == dest.id ? 'selected' : ''}>
                                                    ${dest.city}, ${dest.country}
                                                </option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    
                                    <!-- Price Range -->
                                    <div class="mb-3">
                                        <label class="form-label">Prix (€)</label>
                                        <div class="row g-2">
                                            <div class="col-6">
                                                <input type="number" class="form-control" name="minPrice" 
                                                       value="${minPrice}" placeholder="Min" min="0">
                                            </div>
                                            <div class="col-6">
                                                <input type="number" class="form-control" name="maxPrice" 
                                                       value="${maxPrice}" placeholder="Max" min="0">
                                            </div>
                                        </div>
                                    </div>
                                    
                                    <!-- Duration -->
                                    <div class="mb-3">
                                        <label class="form-label">Durée (jours)</label>
                                        <div class="row g-2">
                                            <div class="col-6">
                                                <input type="number" class="form-control" name="minDuration" 
                                                       value="${minDuration}" placeholder="Min" min="1">
                                            </div>
                                            <div class="col-6">
                                                <input type="number" class="form-control" name="maxDuration" 
                                                       value="${maxDuration}" placeholder="Max" min="1">
                                            </div>
                                        </div>
                                    </div>
                                    
                                    <!-- Difficulty -->
                                    <div class="mb-3">
                                        <label for="difficulty" class="form-label">Difficulté</label>
                                        <select class="form-select" id="difficulty" name="difficulty">
                                            <option value="">Tous les niveaux</option>
                                            <option value="Facile" ${difficultyLevel == 'Facile' ? 'selected' : ''}>Facile</option>
                                            <option value="Moyen" ${difficultyLevel == 'Moyen' ? 'selected' : ''}>Moyen</option>
                                            <option value="Difficile" ${difficultyLevel == 'Difficile' ? 'selected' : ''}>Difficile</option>
                                        </select>
                                    </div>
                                    
                                    <!-- Sort -->
                                    <div class="mb-3">
                                        <label for="sortBy" class="form-label">Trier par</label>
                                        <select class="form-select" id="sortBy" name="sort">
                                            <option value="date" ${sortBy == 'date' ? 'selected' : ''}>Date de départ</option>
                                            <option value="price-asc" ${sortBy == 'price-asc' ? 'selected' : ''}>Prix croissant</option>
                                            <option value="price-desc" ${sortBy == 'price-desc' ? 'selected' : ''}>Prix décroissant</option>
                                            <option value="duration-asc" ${sortBy == 'duration-asc' ? 'selected' : ''}>Durée croissante</option>
                                            <option value="duration-desc" ${sortBy == 'duration-desc' ? 'selected' : ''}>Durée décroissante</option>
                                            <option value="rating" ${sortBy == 'rating' ? 'selected' : ''}>Note</option>
                                            <option value="discount" ${sortBy == 'discount' ? 'selected' : ''}>Promotion</option>
                                        </select>
                                    </div>
                                    
                                    <div class="d-grid gap-2">
                                        <button type="submit" class="btn btn-primary">
                                            <i class="fas fa-search me-2"></i>Appliquer les filtres
                                        </button>
                                        <a href="<c:url value='/search/voyages'/>" class="btn btn-outline-secondary">
                                            <i class="fas fa-redo me-2"></i>Réinitialiser
                                        </a>
                                    </div>
                                </form>
                            </div>
                        </div>
                    </div>
                </div>
                
                <!-- Results -->
                <div class="col-lg-9 col-md-8">
                    <!-- Results Header -->
                    <div class="d-flex justify-content-between align-items-center mb-4">
                        <div>
                            <h4 class="mb-1">Résultats de recherche</h4>
                            <p class="text-muted mb-0">${totalResults} voyage(s) trouvé(s)</p>
                        </div>
                        <div class="d-flex gap-2">
                            <button class="btn btn-outline-secondary" onclick="toggleView()">
                                <i class="fas fa-th-large" id="viewToggle"></i>
                            </button>
                            <select class="form-select form-select-sm" style="width: auto;" onchange="changeSort(this.value)">
                                <option value="date" ${sortBy == 'date' ? 'selected' : ''}>Date</option>
                                <option value="price-asc" ${sortBy == 'price-asc' ? 'selected' : ''}>Prix ↑</option>
                                <option value="price-desc" ${sortBy == 'price-desc' ? 'selected' : ''}>Prix ↓</option>
                                <option value="rating" ${sortBy == 'rating' ? 'selected' : ''}>Note</option>
                            </select>
                        </div>
                    </div>
                    
                    <!-- Results Grid/List -->
                    <div id="resultsContainer" class="row">
                        <c:choose>
                            <c:when test="${empty voyages}">
                                <div class="col-12">
                                    <div class="text-center py-5">
                                        <i class="fas fa-search fa-3x text-muted mb-3"></i>
                                        <h4>Aucun voyage trouvé</h4>
                                        <p class="text-muted">Essayez de modifier vos critères de recherche</p>
                                        <a href="<c:url value='/search/voyages'/>" class="btn btn-primary">
                                            Réinitialiser les filtres
                                        </a>
                                    </div>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <c:forEach items="${voyages}" var="voyage">
                                    <div class="col-lg-4 col-md-6 mb-4 voyage-item">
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
                                                <div class="position-absolute bottom-0 start-0 m-2">
                                                    <span class="badge bg-dark bg-opacity-75">
                                                        <i class="fas fa-map-marker-alt"></i> ${voyage.destination.city}
                                                    </span>
                                                </div>
                                            </div>
                                            <div class="card-body d-flex flex-column">
                                                <h5 class="card-title">${voyage.title}</h5>
                                                <p class="card-text text-muted small">
                                                    <i class="fas fa-globe"></i> ${voyage.destination.country}
                                                </p>
                                                <p class="card-text">${voyage.description}</p>
                                                
                                                <div class="voyage-meta mt-auto">
                                                    <div class="d-flex justify-content-between align-items-center mb-2">
                                                        <span class="badge bg-info">
                                                            <i class="fas fa-calendar"></i> ${voyage.durationDays} jours
                                                        </span>
                                                        <span class="badge bg-secondary">
                                                            <i class="fas fa-signal"></i> ${voyage.difficultyLevel}
                                                        </span>
                                                        <c:if test="${voyage.rating != null}">
                                                            <span class="badge bg-warning">
                                                                <i class="fas fa-star"></i> ${voyage.rating}
                                                            </span>
                                                        </c:if>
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
                                                        <div>
                                                            <button class="btn btn-sm btn-outline-primary me-1" onclick="addToFavorites(${voyage.id})">
                                                                <i class="fas fa-heart"></i>
                                                            </button>
                                                            <a href="<c:url value='/details/voyage/${voyage.id}'/>" class="btn btn-sm btn-primary">
                                                                Détails
                                                            </a>
                                                        </div>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    
                    <!-- Pagination -->
                    <c:if test="${not empty voyages}">
                        <nav aria-label="Pagination des voyages" class="mt-4">
                            <ul class="pagination justify-content-center">
                                <li class="page-item disabled">
                                    <a class="page-link" href="#" tabindex="-1">Précédent</a>
                                </li>
                                <li class="page-item active"><a class="page-link" href="#">1</a></li>
                                <li class="page-item"><a class="page-link" href="#">2</a></li>
                                <li class="page-item"><a class="page-link" href="#">3</a></li>
                                <li class="page-item">
                                    <a class="page-link" href="#">Suivant</a>
                                </li>
                            </ul>
                        </nav>
                    </c:if>
                </div>
            </div>
        </div>
    </section>

    <!-- Footer -->
    <footer>
        <jsp:include page="../fragments/footer.jsp"/>
    </footer>

    <!-- Scripts -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <script src="<c:url value='/static/js/csrf.js'/>"></script>
    <script src="<c:url value='/static/js/search.js'/>"></script>
    
    <script>
        let currentView = 'grid';
        
        function toggleView() {
            const container = document.getElementById('resultsContainer');
            const icon = document.getElementById('viewToggle');
            
            if (currentView === 'grid') {
                container.className = 'voyage-list-view';
                icon.className = 'fas fa-list';
                currentView = 'list';
            } else {
                container.className = 'row';
                icon.className = 'fas fa-th-large';
                currentView = 'grid';
            }
        }
        
        function changeSort(sortValue) {
            const url = new URL(window.location);
            url.searchParams.set('sort', sortValue);
            window.location = url.toString();
        }
        
        function addToFavorites(voyageId) {
            // TODO: Implémenter l'ajout aux favoris
            console.log('Ajouter aux favoris:', voyageId);
        }
        
        // Auto-submit filters on change (optional)
        document.querySelectorAll('#filterForm input, #filterForm select').forEach(element => {
            if (element.type !== 'text') {
                element.addEventListener('change', function() {
                    document.getElementById('filterForm').submit();
                });
            }
        });
    </script>
</body>
</html>
