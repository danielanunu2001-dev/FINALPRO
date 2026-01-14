package com.voyageconnect.controller.rest;

import com.voyageconnect.dto.UserDto;
import com.voyageconnect.dto.UserCreateDto;
import com.voyageconnect.dto.UserUpdateDto;
import com.voyageconnect.dto.UserSearchDto;
import com.voyageconnect.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur REST pour la gestion des utilisateurs.
 * 
 * Fournit les endpoints API pour les opérations CRUD sur les utilisateurs,
 * la gestion des profils et des rôles.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/users")
@CrossOrigin(origins = "${cors.allowed-origins}")
public class UserRestController {

    private final UserService userService;

    public UserRestController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Récupère le profil de l'utilisateur authentifié.
     * 
     * @param authentication l'authentification Spring Security
     * @return profil de l'utilisateur
     */
    @GetMapping("/profile")
    @PreAuthorize("hasRole('ROLE_CLIENT')")
    public ResponseEntity<UserDto> getUserProfile(Authentication authentication) {
        String username = authentication.getName();
        return userService.findUserByUsername(username)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Met à jour le profil de l'utilisateur authentifié.
     * 
     * @param userDto les nouvelles données du profil
     * @param authentication l'authentification Spring Security
     * @return profil mis à jour
     */
    @PutMapping("/profile")
    @PreAuthorize("hasRole('ROLE_CLIENT')")
    public ResponseEntity<UserDto> updateUserProfile(
            @Valid @RequestBody UserUpdateDto userDto,
            Authentication authentication) {
        
        String username = authentication.getName();
        return userService.updateUserProfile(username, userDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Change le mot de passe de l'utilisateur.
     * 
     * @param passwordChangeDto données du changement de mot de passe
     * @param authentication l'authentification Spring Security
     * @return réponse sans contenu
     */
    @PostMapping("/change-password")
    @PreAuthorize("hasRole('ROLE_CLIENT')")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody PasswordChangeDto passwordChangeDto,
            Authentication authentication) {
        
        String username = authentication.getName();
        boolean success = userService.changePassword(username, 
                passwordChangeDto.getCurrentPassword(), 
                passwordChangeDto.getNewPassword());
        
        if (success) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Récupère tous les utilisateurs (admin uniquement).
     * 
     * @param page numéro de page
     * @param size taille de la page
     * @param sort champ de tri
     * @param direction direction de tri
     * @return page d'utilisateurs
     */
    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Page<UserDto>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "username") String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        
        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc") ? 
            Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<UserDto> users = userService.findAllUsers(pageable);
        return ResponseEntity.ok(users);
    }

    /**
     * Récupère un utilisateur par son ID (admin uniquement).
     * 
     * @param id l'ID de l'utilisateur
     * @return utilisateur trouvé
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
        return userService.findUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Crée un nouvel utilisateur (admin uniquement).
     * 
     * @param userDto les données de l'utilisateur
     * @return utilisateur créé
     */
    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<UserDto> createUser(@Valid @RequestBody UserCreateDto userDto) {
        UserDto createdUser = userService.createUser(userDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    /**
     * Met à jour un utilisateur (admin uniquement).
     * 
     * @param id l'ID de l'utilisateur
     * @param userDto les nouvelles données
     * @return utilisateur mis à jour
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<UserDto> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateDto userDto) {
        
        return userService.updateUser(id, userDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Supprime un utilisateur (admin uniquement).
     * 
     * @param id l'ID de l'utilisateur
     * @return réponse sans contenu
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Recherche des utilisateurs avec filtres.
     * 
     * @param searchDto critères de recherche
     * @param page numéro de page
     * @param size taille de la page
     * @return page d'utilisateurs correspondants
     */
    @PostMapping("/search")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Page<UserDto>> searchUsers(
            @Valid @RequestBody UserSearchDto searchDto,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<UserDto> users = userService.searchUsers(searchDto, pageable);
        return ResponseEntity.ok(users);
    }

    /**
     * Recherche simple d'utilisateurs par terme.
     * 
     * @param query terme de recherche
     * @param page numéro de page
     * @param size taille de la page
     * @return page d'utilisateurs correspondants
     */
    @GetMapping("/search/simple")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Page<UserDto>> searchUsersSimple(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<UserDto> users = userService.searchUsers(query, pageable);
        return ResponseEntity.ok(users);
    }

    /**
     * Active ou désactive un utilisateur (admin uniquement).
     * 
     * @param id l'ID de l'utilisateur
     * @param active état d'activation
     * @return utilisateur mis à jour
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<UserDto> updateUserStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {
        
        return userService.updateUserStatus(id, active)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Ajoute un rôle à un utilisateur (admin uniquement).
     * 
     * @param id l'ID de l'utilisateur
     * @param role nom du rôle
     * @return utilisateur mis à jour
     */
    @PostMapping("/{id}/roles")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<UserDto> addRoleToUser(
            @PathVariable Long id,
            @RequestParam String role) {
        
        return userService.addRoleToUser(id, role)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Retire un rôle à un utilisateur (admin uniquement).
     * 
     * @param id l'ID de l'utilisateur
     * @param role nom du rôle
     * @return utilisateur mis à jour
     */
    @DeleteMapping("/{id}/roles/{role}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<UserDto> removeRoleFromUser(
            @PathVariable Long id,
            @PathVariable String role) {
        
        return userService.removeRoleFromUser(id, role)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Récupère les utilisateurs par rôle (admin uniquement).
     * 
     * @param role nom du rôle
     * @param page numéro de page
     * @param size taille de la page
     * @return page d'utilisateurs avec ce rôle
     */
    @GetMapping("/role/{role}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Page<UserDto>> getUsersByRole(
            @PathVariable String role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<UserDto> users = userService.findUsersByRole(role, pageable);
        return ResponseEntity.ok(users);
    }

    /**
     * Vérifie si un nom d'utilisateur est disponible.
     * 
     * @param username nom d'utilisateur à vérifier
     * @return true si disponible, false sinon
     */
    @GetMapping("/check-username")
    public ResponseEntity<Boolean> checkUsernameAvailability(@RequestParam String username) {
        boolean available = userService.isUsernameAvailable(username);
        return ResponseEntity.ok(available);
    }

    /**
     * Vérifie si un email est disponible.
     * 
     * @param email email à vérifier
     * @return true si disponible, false sinon
     */
    @GetMapping("/check-email")
    public ResponseEntity<Boolean> checkEmailAvailability(@RequestParam String email) {
        boolean available = userService.isEmailAvailable(email);
        return ResponseEntity.ok(available);
    }

    /**
     * Réinitialise le mot de passe d'un utilisateur (admin uniquement).
     * 
     * @param id l'ID de l'utilisateur
     * @return réponse sans contenu
     */
    @PostMapping("/{id}/reset-password")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Récupère les statistiques des utilisateurs (admin uniquement).
     * 
     * @return statistiques des utilisateurs
     */
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<UserStatsDto> getUserStats() {
        UserStatsDto stats = userService.getUserStats();
        return ResponseEntity.ok(stats);
    }

    /**
     * Exporte les utilisateurs au format CSV (admin uniquement).
     * 
     * @param searchDto critères de recherche optionnels
     * @return fichier CSV
     */
    @PostMapping("/export")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<byte[]> exportUsers(
            @RequestBody(required = false) UserSearchDto searchDto) {
        
        byte[] csvData = userService.exportUsersToCsv(searchDto);
        return ResponseEntity.ok()
                .header("Content-Type", "text/csv")
                .header("Content-Disposition", "attachment; filename=users.csv")
                .body(csvData);
    }

    /**
     * DTO pour le changement de mot de passe.
     */
    public static class PasswordChangeDto {
        private String currentPassword;
        private String newPassword;
        private String confirmPassword;

        // Getters et Setters
        public String getCurrentPassword() { return currentPassword; }
        public void setCurrentPassword(String currentPassword) { this.currentPassword = currentPassword; }

        public String getNewPassword() { return newPassword; }
        public void setNewPassword(String newPassword) { this.newPassword = newPassword; }

        public String getConfirmPassword() { return confirmPassword; }
        public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    }

    /**
     * DTO pour les statistiques des utilisateurs.
     */
    public static class UserStatsDto {
        private long totalUsers;
        private long activeUsers;
        private long inactiveUsers;
        private long adminUsers;
        private long clientUsers;
        private long usersThisMonth;
        private long usersThisYear;

        // Getters et Setters
        public long getTotalUsers() { return totalUsers; }
        public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }

        public long getActiveUsers() { return activeUsers; }
        public void setActiveUsers(long activeUsers) { this.activeUsers = activeUsers; }

        public long getInactiveUsers() { return inactiveUsers; }
        public void setInactiveUsers(long inactiveUsers) { this.inactiveUsers = inactiveUsers; }

        public long getAdminUsers() { return adminUsers; }
        public void setAdminUsers(long adminUsers) { this.adminUsers = adminUsers; }

        public long getClientUsers() { return clientUsers; }
        public void setClientUsers(long clientUsers) { this.clientUsers = clientUsers; }

        public long getUsersThisMonth() { return usersThisMonth; }
        public void setUsersThisMonth(long usersThisMonth) { this.usersThisMonth = usersThisMonth; }

        public long getUsersThisYear() { return usersThisYear; }
        public void setUsersThisYear(long usersThisYear) { this.usersThisYear = usersThisYear; }
    }
}
