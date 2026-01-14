<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

<nav class="navbar navbar-expand-lg navbar-dark bg-primary sticky-top">
    <div class="container">
        <a class="navbar-brand fw-bold" href="<c:url value='/'/>">
            <i class="fas fa-globe-americas me-2"></i>VoyageConnect
        </a>
        
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
            <span class="navbar-toggler-icon"></span>
        </button>
        
        <div class="collapse navbar-collapse" id="navbarNav">
            <ul class="navbar-nav me-auto">
                <li class="nav-item">
                    <a class="nav-link" href="<c:url value='/'/>">
                        <i class="fas fa-home me-1"></i> Accueil
                    </a>
                </li>
                <li class="nav-item dropdown">
                    <a class="nav-link dropdown-toggle" href="#" id="voyagesDropdown" role="button" data-bs-toggle="dropdown">
                        <i class="fas fa-route me-1"></i> Voyages
                    </a>
                    <ul class="dropdown-menu">
                        <li><a class="dropdown-item" href="<c:url value='/search/voyages'/>">Tous les voyages</a></li>
                        <li><a class="dropdown-item" href="<c:url value='/search/voyages?featured=true'/>">Voyages en vedette</a></li>
                        <li><a class="dropdown-item" href="<c:url value='/search/voyages?discount=true'/>">Offres spéciales</a></li>
                        <li><hr class="dropdown-divider"></li>
                        <li><a class="dropdown-item" href="<c:url value='/search/destinations'/>">Destinations</a></li>
                    </ul>
                </li>
                <li class="nav-item">
                    <a class="nav-link" href="<c:url value='/search/hotels'/>">
                        <i class="fas fa-hotel me-1"></i> Hôtels
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link" href="<c:url value='/search/flights'/>">
                        <i class="fas fa-plane me-1"></i> Vols
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link" href="<c:url value='/about'/>">
                        <i class="fas fa-info-circle me-1"></i> À propos
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link" href="<c:url value='/contact'/>">
                        <i class="fas fa-envelope me-1"></i> Contact
                    </a>
                </li>
            </ul>
            
            <!-- Search Bar -->
            <form class="d-flex me-3" action="<c:url value='/search/voyages'/>" method="GET">
                <input class="form-control me-2" type="search" name="q" placeholder="Rechercher..." aria-label="Search">
                <button class="btn btn-outline-light" type="submit">
                    <i class="fas fa-search"></i>
                </button>
            </form>
            
            <!-- User Menu -->
            <ul class="navbar-nav">
                <sec:authorize access="isAnonymous()">
                    <li class="nav-item">
                        <a class="nav-link" href="<c:url value='/auth/login'/>">
                            <i class="fas fa-sign-in-alt me-1"></i> Connexion
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="<c:url value='/auth/register'/>">
                            <i class="fas fa-user-plus me-1"></i> Inscription
                        </a>
                    </li>
                </sec:authorize>
                
                <sec:authorize access="isAuthenticated()">
                    <li class="nav-item dropdown">
                        <a class="nav-link dropdown-toggle" href="#" id="userDropdown" role="button" data-bs-toggle="dropdown">
                            <i class="fas fa-user me-1"></i>
                            <sec:authentication property="principal.username"/>
                        </a>
                        <ul class="dropdown-menu dropdown-menu-end">
                            <li><a class="dropdown-item" href="<c:url value='/auth/profile'/>">
                                <i class="fas fa-user me-2"></i> Mon profil
                            </a></li>
                            <li><a class="dropdown-item" href="<c:url value='/bookings'/>">
                                <i class="fas fa-ticket-alt me-2"></i> Mes réservations
                            </a></li>
                            <li><a class="dropdown-item" href="<c:url value='/favorites'/>">
                                <i class="fas fa-heart me-2"></i> Mes favoris
                            </a></li>
                            <li><hr class="dropdown-divider"></li>
                            <li><a class="dropdown-item" href="<c:url value='/auth/change-password'/>">
                                <i class="fas fa-key me-2"></i> Changer mot de passe
                            </a></li>
                            <sec:authorize access="hasRole('ROLE_ADMIN')">
                                <li><hr class="dropdown-divider"></li>
                                <li><a class="dropdown-item" href="<c:url value='/admin'/>">
                                    <i class="fas fa-cog me-2"></i> Administration
                                </a></li>
                            </sec:authorize>
                            <li><hr class="dropdown-divider"></li>
                            <li>
                                <form action="<c:url value='/logout'/>" method="post">
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                    <button type="submit" class="dropdown-item">
                                        <i class="fas fa-sign-out-alt me-2"></i> Déconnexion
                                    </button>
                                </form>
                            </li>
                        </ul>
                    </li>
                </sec:authorize>
            </ul>
        </div>
    </div>
</nav>

<!-- Cart Icon (Floating) -->
<div class="cart-float">
    <button class="btn btn-warning position-relative" onclick="toggleCart()">
        <i class="fas fa-shopping-cart"></i>
        <span class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger" id="cartCount">
            0
        </span>
    </button>
</div>
