package com.voyageconnect.config;

import com.voyageconnect.service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.session.HttpSessionEventPublisher;

/**
 * Configuration de sécurité Spring Security.
 * 
 * Configure l'authentification, l'autorisation, la gestion des sessions
 * et les règles d'accès pour l'application.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final UserService userService;
    private final CustomUserDetailsService customUserDetailsService;

    public SecurityConfig(UserService userService, CustomUserDetailsService customUserDetailsService) {
        this.userService = userService;
        this.customUserDetailsService = customUserDetailsService;
    }

    /**
     * Configure le filtre de sécurité principal.
     * 
     * @param http la configuration HTTP de Spring Security
     * @return la chaîne de filtres de sécurité
     * @throws Exception en cas d'erreur de configuration
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Configuration CSRF
            .csrf(csrf -> csrf
                .csrfTokenRepository(CustomCsrfTokenRepository.withHttpOnlyFalse())
                .ignoringRequestMatchers("/api/v1/payments/stripe/webhook")
            )
            
            // Configuration des headers de sécurité
            .headers(headers -> headers
                .frameOptions().deny()
                .contentTypeOptions().and()
                .httpStrictTransportSecurity(hstsConfig -> hstsConfig
                    .maxAgeInSeconds(31536000)
                    .includeSubdomains(true)
                )
                .and()
                .cacheControl()
            )
            
            // Configuration des sessions
            .sessionManagement(session -> session
                .sessionCreationPolicy(org.springframework.security.config.http.SessionCreationPolicy.IF_REQUIRED)
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
                .sessionRegistry(sessionRegistry())
                .and()
                .invalidSessionUrl("/auth/login?expired=true")
            )
            
            // Configuration de l'authentification
            .formLogin(form -> form
                .loginPage("/auth/login")
                .loginProcessingUrl("/auth/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/auth/login?error=true")
                .usernameParameter("username")
                .passwordParameter("password")
                .permitAll()
            )
            
            // Configuration de la déconnexion
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/auth/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .clearAuthentication(true)
                .permitAll()
            )
            
            // Configuration du remember me
            .rememberMe(remember -> remember
                .key("voyageconnect-remember-me-key")
                .tokenValiditySeconds(86400 * 30) // 30 jours
                .userDetailsService(customUserDetailsService)
                .rememberMeCookieName("remember-me")
                .rememberMeParameter("remember-me")
            )
            
            // Configuration des règles d'accès
            .authorizeHttpRequests(authz -> authz
                // Pages publiques
                .requestMatchers("/", "/about", "/contact", "/faq", "/terms", "/privacy").permitAll()
                .requestMatchers("/auth/login", "/auth/register", "/auth/forgot-password").permitAll()
                .requestMatchers("/static/**", "/css/**", "/js/**", "/images/**").permitAll()
                .requestMatchers("/error", "/404", "/500").permitAll()
                
                // API publiques
                .requestMatchers("/api/v1/voyages/**").permitAll()
                .requestMatchers("/api/v1/destinations/**").permitAll()
                .requestMatchers("/api/v1/hotels/**").permitAll()
                .requestMatchers("/api/v1/flights/**").permitAll()
                .requestMatchers("/api/v1/search/**").permitAll()
                .requestMatchers("/api/v1/check-username", "/api/v1/check-email").permitAll()
                
                // Webhooks (doivent être publics pour Stripe/PayPal)
                .requestMatchers("/api/v1/payments/stripe/webhook").permitAll()
                .requestMatchers("/api/v1/payments/paypal/webhook").permitAll()
                
                // Ressources nécessitant une authentification
                .requestMatchers("/auth/profile", "/auth/change-password").authenticated()
                .requestMatchers("/bookings/**", "/favorites/**", "/cart/**").authenticated()
                .requestMatchers("/api/v1/users/profile", "/api/v1/users/change-password").authenticated()
                .requestMatchers("/api/v1/bookings/**", "/api/v1/favorites/**", "/api/v1/cart/**").authenticated()
                
                // Administration
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/users/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/voyages/admin/**").hasRole("ADMIN")
                
                // Toutes les autres requêtes nécessitent une authentification
                .anyRequest().authenticated()
            )
            
            // Gestion des exceptions
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(new CustomAuthenticationEntryPoint())
                .accessDeniedHandler(new CustomAccessDeniedHandler())
            );

        return http.build();
    }

    /**
     * Configure le fournisseur d'authentification.
     * 
     * @return le fournisseur d'authentification configuré
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Configure le gestionnaire d'authentification.
     * 
     * @param config la configuration d'authentification
     * @return le gestionnaire d'authentification
     * @throws Exception en cas d'erreur de configuration
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Configure l'encodeur de mot de passe.
     * 
     * @return l'encodeur BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    /**
     * Configure le registre de sessions.
     * 
     * @return le registre de sessions
     */
    @Bean
    public org.springframework.security.core.session.SessionRegistry sessionRegistry() {
        return new org.springframework.security.core.session.SessionRegistryImpl();
    }

    /**
     * Configure le publisher d'événements de session HTTP.
     * 
     * @return le publisher d'événements de session
     */
    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    /**
     * Configure le filtre de sécurité personnalisé pour les logs.
     * 
     * @return le filtre de sécurité personnalisé
     */
    @Bean
    public CustomSecurityFilter customSecurityFilter() {
        return new CustomSecurityFilter();
    }
}
