package com.voyageconnect.config;

import com.voyageconnect.entity.User;
import com.voyageconnect.service.UserService;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service personnalisé pour charger les détails utilisateur.
 * 
 * Implémente UserDetailsService pour l'intégration avec Spring Security
 * et charge les utilisateurs depuis la base de données avec leurs rôles.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserService userService;

    public CustomUserDetailsService(UserService userService) {
        this.userService = userService;
    }

    /**
     * Charge un utilisateur par son nom d'utilisateur ou email.
     * 
     * @param username le nom d'utilisateur ou l'email
     * @return les détails de l'utilisateur
     * @throws UsernameNotFoundException si l'utilisateur n'est pas trouvé
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Essayer de trouver par nom d'utilisateur d'abord
        User user = userService.findUserByUsername(username)
                .orElse(null);

        // Si non trouvé, essayer par email
        if (user == null) {
            user = userService.findUserByEmail(username)
                    .orElseThrow(() -> new UsernameNotFoundException(
                        "Utilisateur non trouvé: " + username));
        }

        if (!user.getIsActive()) {
            throw new UsernameNotFoundException(
                "Utilisateur désactivé: " + username);
        }

        return createSpringUser(user);
    }

    /**
     * Crée un objet Spring User à partir de notre entité User.
     * 
     * @param user l'entité utilisateur
     * @return l'utilisateur Spring Security
     */
    private org.springframework.security.core.userdetails.User createSpringUser(User user) {
        List<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
                .collect(Collectors.toList());

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.getIsActive(),
                true, // accountNonExpired
                true, // credentialsNonExpired
                true, // accountNonLocked
                authorities
        );
    }

    /**
     * Vérifie si un utilisateur existe et est actif.
     * 
     * @param username le nom d'utilisateur ou email
     * @return true si l'utilisateur existe et est actif
     */
    @Transactional(readOnly = true)
    public boolean isUserActive(String username) {
        try {
            UserDetails userDetails = loadUserByUsername(username);
            return userDetails.isEnabled();
        } catch (UsernameNotFoundException e) {
            return false;
        }
    }

    /**
     * Récupère les autorités d'un utilisateur.
     * 
     * @param username le nom d'utilisateur
     * @return la liste des autorités
     */
    @Transactional(readOnly = true)
    public List<GrantedAuthority> getUserAuthorities(String username) {
        try {
            UserDetails userDetails = loadUserByUsername(username);
            return (List<GrantedAuthority>) userDetails.getAuthorities();
        } catch (UsernameNotFoundException e) {
            return List.of();
        }
    }

    /**
     * Vérifie si un utilisateur a un rôle spécifique.
     * 
     * @param username le nom d'utilisateur
     * @param role le rôle à vérifier
     * @return true si l'utilisateur a le rôle
     */
    @Transactional(readOnly = true)
    public boolean hasRole(String username, String role) {
        List<GrantedAuthority> authorities = getUserAuthorities(username);
        String roleWithPrefix = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        
        return authorities.stream()
                .anyMatch(auth -> auth.getAuthority().equals(roleWithPrefix));
    }

    /**
     * Vérifie si un utilisateur est administrateur.
     * 
     * @param username le nom d'utilisateur
     * @return true si l'utilisateur est administrateur
     */
    @Transactional(readOnly = true)
    public boolean isAdmin(String username) {
        return hasRole(username, "ADMIN");
    }

    /**
     * Vérifie si un utilisateur est client.
     * 
     * @param username le nom d'utilisateur
     * @return true si l'utilisateur est client
     */
    @Transactional(readOnly = true)
    public boolean isClient(String username) {
        return hasRole(username, "CLIENT");
    }
}
