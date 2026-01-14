<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Inscription - VoyageConnect</title>
    <meta name="description" content="Créez votre compte VoyageConnect">
    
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

    <!-- Register Section -->
    <section class="py-5">
        <div class="container">
            <div class="row justify-content-center">
                <div class="col-lg-6 col-md-8">
                    <div class="card shadow-lg">
                        <div class="card-body p-5">
                            <!-- Logo/Title -->
                            <div class="text-center mb-4">
                                <i class="fas fa-globe-americas fa-3x text-primary mb-3"></i>
                                <h3 class="card-title">Créer un compte</h3>
                                <p class="text-muted">Rejoignez VoyageConnect et accédez à des voyages exceptionnels</p>
                            </div>

                            <!-- Error Message -->
                            <c:if test="${error != null}">
                                <div class="alert alert-danger alert-dismissible fade show" role="alert">
                                    <i class="fas fa-exclamation-triangle me-2"></i>
                                    ${error}
                                    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                                </div>
                            </c:if>

                            <!-- Register Form -->
                            <form:form modelAttribute="user" action="${pageContext.request.contextPath}/auth/register" method="post">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                
                                <!-- Account Information -->
                                <h5 class="mb-3"><i class="fas fa-user me-2"></i>Informations du compte</h5>
                                
                                <div class="row">
                                    <div class="col-md-6 mb-3">
                                        <label for="username" class="form-label">Nom d'utilisateur *</label>
                                        <form:input path="username" class="form-control" id="username" 
                                                   placeholder="Choisissez un nom d'utilisateur" required="minlength="3" maxlength="50"/>
                                        <form:errors path="username" cssClass="text-danger small"/>
                                        <div class="form-text">3-50 caractères, lettres, chiffres et underscores uniquement</div>
                                    </div>
                                    
                                    <div class="col-md-6 mb-3">
                                        <label for="email" class="form-label">Email *</label>
                                        <form:input path="email" type="email" class="form-control" id="email" 
                                                   placeholder="votre@email.com" required/>
                                        <form:errors path="email" cssClass="text-danger small"/>
                                    </div>
                                </div>
                                
                                <div class="row">
                                    <div class="col-md-6 mb-3">
                                        <label for="password" class="form-label">Mot de passe *</label>
                                        <div class="input-group">
                                            <form:password path="password" class="form-control" id="password" 
                                                          placeholder="Choisissez un mot de passe" required="minlength="6"/>
                                            <button class="btn btn-outline-secondary" type="button" onclick="togglePassword('password')">
                                                <i class="fas fa-eye" id="passwordToggle"></i>
                                            </button>
                                        </div>
                                        <form:errors path="password" cssClass="text-danger small"/>
                                        <div class="form-text">Minimum 6 caractères</div>
                                    </div>
                                    
                                    <div class="col-md-6 mb-3">
                                        <label for="confirmPassword" class="form-label">Confirmer le mot de passe *</label>
                                        <div class="input-group">
                                            <form:password path="confirmPassword" class="form-control" id="confirmPassword" 
                                                          placeholder="Répétez le mot de passe" required/>
                                            <button class="btn btn-outline-secondary" type="button" onclick="togglePassword('confirmPassword')">
                                                <i class="fas fa-eye" id="confirmPasswordToggle"></i>
                                            </button>
                                        </div>
                                        <form:errors path="confirmPassword" cssClass="text-danger small"/>
                                    </div>
                                </div>
                                
                                <!-- Personal Information -->
                                <h5 class="mb-3 mt-4"><i class="fas fa-user-tag me-2"></i>Informations personnelles</h5>
                                
                                <div class="row">
                                    <div class="col-md-6 mb-3">
                                        <label for="firstName" class="form-label">Prénom</label>
                                        <form:input path="firstName" class="form-control" id="firstName" 
                                                   placeholder="Votre prénom" maxlength="50"/>
                                        <form:errors path="firstName" cssClass="text-danger small"/>
                                    </div>
                                    
                                    <div class="col-md-6 mb-3">
                                        <label for="lastName" class="form-label">Nom</label>
                                        <form:input path="lastName" class="form-control" id="lastName" 
                                                   placeholder="Votre nom" maxlength="50"/>
                                        <form:errors path="lastName" cssClass="text-danger small"/>
                                    </div>
                                </div>
                                
                                <div class="mb-3">
                                    <label for="phoneNumber" class="form-label">Numéro de téléphone</label>
                                    <form:input path="phoneNumber" class="form-control" id="phoneNumber" 
                                               placeholder="+33 6 12 34 56 78" maxlength="20"/>
                                    <form:errors path="phoneNumber" cssClass="text-danger small"/>
                                    <div class="form-text">Optionnel, pour vous contacter concernant vos réservations</div>
                                </div>
                                
                                <!-- Terms and Conditions -->
                                <div class="mb-4">
                                    <div class="form-check">
                                        <input class="form-check-input" type="checkbox" id="terms" required>
                                        <label class="form-check-label" for="terms">
                                            J'accepte les <a href="<c:url value='/terms'/>" target="_blank">conditions générales</a> 
                                            et la <a href="<c:url value='/privacy'/>" target="_blank">politique de confidentialité</a> *
                                        </label>
                                    </div>
                                </div>
                                
                                <!-- Marketing Consent -->
                                <div class="mb-4">
                                    <div class="form-check">
                                        <input class="form-check-input" type="checkbox" id="marketing" checked>
                                        <label class="form-check-label" for="marketing">
                                            Je souhaite recevoir des offres et actualités de VoyageConnect par email
                                        </label>
                                    </div>
                                </div>
                                
                                <!-- Submit Button -->
                                <div class="d-grid gap-2">
                                    <button type="submit" class="btn btn-primary btn-lg">
                                        <i class="fas fa-user-plus me-2"></i> Créer mon compte
                                    </button>
                                </div>
                            </form:form>

                            <!-- Social Register -->
                            <div class="divider">
                                <span>ou</span>
                            </div>
                            
                            <div class="d-grid gap-2">
                                <button class="btn btn-outline-primary" onclick="socialRegister('google')">
                                    <i class="fab fa-google me-2"></i> S'inscrire avec Google
                                </button>
                                <button class="btn btn-outline-primary" onclick="socialRegister('facebook')">
                                    <i class="fab fa-facebook-f me-2"></i> S'inscrire avec Facebook
                                </button>
                            </div>
                        </div>
                    </div>
                    
                    <!-- Login Link -->
                    <div class="text-center mt-4">
                        <p class="text-muted">
                            Déjà un compte ? 
                            <a href="<c:url value='/auth/login'/>" class="text-decoration-none fw-bold">
                                Se connecter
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
        function togglePassword(fieldId) {
            const passwordInput = document.getElementById(fieldId);
            const toggleIcon = document.getElementById(fieldId + 'Toggle');
            
            if (passwordInput.type === 'password') {
                passwordInput.type = 'text';
                toggleIcon.classList.remove('fa-eye');
                toggleIcon.classList.add('fa-eye-slash');
            } else {
                passwordInput.type = 'password';
                toggleIcon.classList.remove('fa-eye-slash');
                toggleIcon.classList.add('fa-eye');
            }
        }
        
        function socialRegister(provider) {
            // TODO: Implémenter l'inscription sociale
            alert('Inscription avec ' + provider + ' - Fonctionnalité à venir');
        }
        
        // Password strength indicator
        document.getElementById('password').addEventListener('input', function() {
            const password = this.value;
            const strength = checkPasswordStrength(password);
            updatePasswordStrength(strength);
        });
        
        function checkPasswordStrength(password) {
            let strength = 0;
            
            if (password.length >= 6) strength++;
            if (password.length >= 10) strength++;
            if (/[a-z]/.test(password)) strength++;
            if (/[A-Z]/.test(password)) strength++;
            if (/[0-9]/.test(password)) strength++;
            if (/[^a-zA-Z0-9]/.test(password)) strength++;
            
            return strength;
        }
        
        function updatePasswordStrength(strength) {
            const strengthBar = document.getElementById('passwordStrength');
            if (!strengthBar) {
                // Create strength indicator if it doesn't exist
                const passwordField = document.getElementById('password');
                const indicator = document.createElement('div');
                indicator.id = 'passwordStrength';
                indicator.className = 'mt-2';
                indicator.innerHTML = `
                    <div class="progress" style="height: 5px;">
                        <div class="progress-bar" role="progressbar" style="width: 0%"></div>
                    </div>
                    <small class="text-muted">Force du mot de passe</small>
                `;
                passwordField.parentNode.appendChild(indicator);
            }
            
            const progressBar = document.querySelector('#passwordStrength .progress-bar');
            const percentage = (strength / 6) * 100;
            
            progressBar.style.width = percentage + '%';
            progressBar.className = 'progress-bar bg-' + getStrengthColor(strength);
            
            const strengthText = ['Très faible', 'Faible', 'Moyen', 'Correct', 'Fort', 'Très fort'][strength - 1] || '';
            document.querySelector('#passwordStrength small').textContent = strengthText || 'Force du mot de passe';
        }
        
        function getStrengthColor(strength) {
            if (strength <= 2) return 'danger';
            if (strength <= 3) return 'warning';
            if (strength <= 4) return 'info';
            return 'success';
        }
        
        // Auto-focus on username field
        document.addEventListener('DOMContentLoaded', function() {
            document.getElementById('username').focus();
        });
    </script>
</body>
</html>
