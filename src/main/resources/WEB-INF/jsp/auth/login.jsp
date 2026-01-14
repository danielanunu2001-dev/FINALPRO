<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Connexion - VoyageConnect</title>
    <meta name="description" content="Connectez-vous à votre compte VoyageConnect">
    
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
<body class="bg-light">
    <!-- Header -->
    <header>
        <jsp:include page="../fragments/header.jsp"/>
    </header>

    <!-- Login Section -->
    <section class="py-5">
        <div class="container">
            <div class="row justify-content-center">
                <div class="col-lg-5 col-md-7">
                    <div class="card shadow-lg">
                        <div class="card-body p-5">
                            <!-- Logo/Title -->
                            <div class="text-center mb-4">
                                <i class="fas fa-globe-americas fa-3x text-primary mb-3"></i>
                                <h3 class="card-title">Connexion</h3>
                                <p class="text-muted">Connectez-vous à votre compte VoyageConnect</p>
                            </div>

                            <!-- Success Message -->
                            <c:if test="${param.registered != null}">
                                <div class="alert alert-success alert-dismissible fade show" role="alert">
                                    <i class="fas fa-check-circle me-2"></i>
                                    Votre compte a été créé avec succès. Vous pouvez maintenant vous connecter.
                                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                                </div>
                            </c:if>

                            <!-- Error Message -->
                            <c:if test="${error != null}">
                                <div class="alert alert-danger alert-dismissible fade show" role="alert">
                                    <i class="fas fa-exclamation-triangle me-2"></i>
                                    ${error}
                                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                                </div>
                            </c:if>

                            <!-- Logout Message -->
                            <c:if test="${message != null}">
                                <div class="alert alert-info alert-dismissible fade show" role="alert">
                                    <i class="fas fa-info-circle me-2"></i>
                                    ${message}
                                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                                </div>
                            </c:if>

                            <!-- Login Form -->
                            <form action="<c:url value='/auth/login'/>" method="post">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                
                                <div class="mb-3">
                                    <label for="username" class="form-label">
                                        <i class="fas fa-user me-1"></i> Nom d'utilisateur ou Email
                                    </label>
                                    <input type="text" class="form-control" id="username" name="username" 
                                           placeholder="Entrez votre nom d'utilisateur ou email" required>
                                </div>
                                
                                <div class="mb-3">
                                    <label for="password" class="form-label">
                                        <i class="fas fa-lock me-1"></i> Mot de passe
                                    </label>
                                    <div class="input-group">
                                        <input type="password" class="form-control" id="password" name="password" 
                                               placeholder="Entrez votre mot de passe" required>
                                        <button class="btn btn-outline-secondary" type="button" onclick="togglePassword()">
                                            <i class="fas fa-eye" id="passwordToggle"></i>
                                        </button>
                                    </div>
                                </div>
                                
                                <div class="mb-3 form-check">
                                    <input type="checkbox" class="form-check-input" id="rememberMe" name="remember-me">
                                    <label class="form-check-label" for="rememberMe">
                                        Se souvenir de moi
                                    </label>
                                </div>
                                
                                <div class="d-grid gap-2 mb-3">
                                    <button type="submit" class="btn btn-primary">
                                        <i class="fas fa-sign-in-alt me-2"></i> Se connecter
                                    </button>
                                </div>
                                
                                <div class="text-center">
                                    <a href="<c:url value='/auth/forgot-password'/>" class="text-decoration-none">
                                        Mot de passe oublié ?
                                    </a>
                                </div>
                            </form>

                            <!-- Social Login -->
                            <div class="divider">
                                <span>ou</span>
                            </div>
                            
                            <div class="d-grid gap-2">
                                <button class="btn btn-outline-primary" onclick="socialLogin('google')">
                                    <i class="fab fa-google me-2"></i> Continuer avec Google
                                </button>
                                <button class="btn btn-outline-primary" onclick="socialLogin('facebook')">
                                    <i class="fab fa-facebook-f me-2"></i> Continuer avec Facebook
                                </button>
                            </div>
                        </div>
                    </div>
                    
                    <!-- Register Link -->
                    <div class="text-center mt-4">
                        <p class="text-muted">
                            Pas encore de compte ? 
                            <a href="<c:url value='/auth/register'/>" class="text-decoration-none fw-bold">
                                Créer un compte
                            </a>
                        </p>
                    </div>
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
    
    <script>
        function togglePassword() {
            const passwordInput = document.getElementById('password');
            const passwordToggle = document.getElementById('passwordToggle');
            
            if (passwordInput.type === 'password') {
                passwordInput.type = 'text';
                passwordToggle.classList.remove('fa-eye');
                passwordToggle.classList.add('fa-eye-slash');
            } else {
                passwordInput.type = 'password';
                passwordToggle.classList.remove('fa-eye-slash');
                passwordToggle.classList.add('fa-eye');
            }
        }
        
        function socialLogin(provider) {
            // TODO: Implémenter la connexion sociale
            alert('Connexion avec ' + provider + ' - Fonctionnalité à venir');
        }
        
        // Auto-focus sur le champ username au chargement
        document.addEventListener('DOMContentLoaded', function() {
            document.getElementById('username').focus();
        });
    </script>
</body>
</html>
