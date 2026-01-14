package com.voyageconnect.repository;

import com.voyageconnect.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository Spring Data JPA pour l'entité User.
 * 
 * Fournit les opérations de base et des requêtes personnalisées
 * pour la gestion des utilisateurs du système.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Recherche un utilisateur par son nom d'utilisateur.
     * 
     * @param username le nom d'utilisateur à rechercher
     * @return l'utilisateur trouvé ou Optional.empty()
     */
    Optional<User> findByUsername(String username);

    /**
     * Recherche un utilisateur par son email.
     * 
     * @param email l'email à rechercher
     * @return l'utilisateur trouvé ou Optional.empty()
     */
    Optional<User> findByEmail(String email);

    /**
     * Vérifie si un utilisateur existe avec ce nom d'utilisateur.
     * 
     * @param username le nom d'utilisateur à vérifier
     * @return true si l'utilisateur existe, false sinon
     */
    boolean existsByUsername(String username);

    /**
     * Vérifie si un utilisateur existe avec cet email.
     * 
     * @param email l'email à vérifier
     * @return true si l'utilisateur existe, false sinon
     */
    boolean existsByEmail(String email);

    /**
     * Recherche un utilisateur par son nom d'utilisateur ou email.
     * 
     * @param username le nom d'utilisateur ou email
     * @return l'utilisateur trouvé ou Optional.empty()
     */
    @Query("SELECT u FROM User u WHERE u.username = :username OR u.email = :username")
    Optional<User> findByUsernameOrEmail(@Param("username") String username);

    /**
     * Compte le nombre d'utilisateurs actifs.
     * 
     * @return le nombre d'utilisateurs actifs
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.enabled = true")
    long countActiveUsers();

    /**
     * Recherche des utilisateurs par leur statut activé.
     * 
     * @param enabled le statut activé
     * @return la liste des utilisateurs correspondants
     */
    @Query("SELECT u FROM User u WHERE u.enabled = :enabled")
    java.util.List<User> findByEnabled(@Param("enabled") Boolean enabled);

    /**
     * Recherche des utilisateurs par rôle.
     * 
     * @param roleId l'ID du rôle
     * @return la liste des utilisateurs ayant ce rôle
     */
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.id = :roleId")
    java.util.List<User> findByRoleId(@Param("roleId") Long roleId);

    /**
     * Compte le nombre d'utilisateurs ayant un rôle spécifique.
     * 
     * @param roleId l'ID du rôle
     * @return le nombre d'utilisateurs
     */
    @Query("SELECT COUNT(u) FROM User u JOIN u.roles r WHERE r.id = :roleId")
    long countByRoleId(@Param("roleId") Long roleId);

    /**
     * Recherche des utilisateurs par nom de rôle.
     * 
     * @param roleName le nom du rôle
     * @return la liste des utilisateurs ayant ce rôle
     */
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = :roleName")
    java.util.List<User> findByRoleName(@Param("roleName") String roleName);

    /**
     * Recherche des utilisateurs avec leurs rôles chargés.
     * 
     * @return la liste des utilisateurs avec rôles
     */
    @Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.roles")
    java.util.List<User> findAllWithRoles();

    /**
     * Recherche un utilisateur par son nom d'utilisateur avec ses rôles.
     * 
     * @param username le nom d'utilisateur
     * @return l'utilisateur trouvé avec ses rôles
     */
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles WHERE u.username = :username")
    Optional<User> findByUsernameWithRoles(@Param("username") String username);

    /**
     * Recherche des utilisateurs par terme de recherche (nom, prénom, email).
     * 
     * @param searchTerm le terme de recherche
     * @return la liste des utilisateurs correspondants
     */
    @Query("SELECT u FROM User u WHERE " +
           "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    java.util.List<User> searchUsers(@Param("searchTerm") String searchTerm);
}
