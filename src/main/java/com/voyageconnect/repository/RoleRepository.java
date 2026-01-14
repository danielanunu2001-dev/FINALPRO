package com.voyageconnect.repository;

import com.voyageconnect.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository Spring Data JPA pour l'entité Role.
 * 
 * Fournit les opérations de base pour la gestion des rôles
 * du système de sécurité.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * Recherche un rôle par son nom.
     * 
     * @param name le nom du rôle à rechercher
     * @return le rôle trouvé ou Optional.empty()
     */
    Optional<Role> findByName(String name);

    /**
     * Recherche des rôles par nom contenant le terme (insensible à la casse).
     * 
     * @param name le terme de recherche
     * @return la liste des rôles correspondants
     */
    List<Role> findByNameContainingIgnoreCase(@Param("name") String name);

    /**
     * Recherche tous les rôles actifs.
     * 
     * @return la liste des rôles actifs
     */
    List<Role> findByIsActiveTrue();

    /**
     * Recherche tous les rôles inactifs.
     * 
     * @return la liste des rôles inactifs
     */
    List<Role> findByIsActiveFalse();

    /**
     * Vérifie si un rôle existe avec ce nom.
     * 
     * @param name le nom du rôle à vérifier
     * @return true si le rôle existe, false sinon
     */
    boolean existsByName(String name);

    /**
     * Compte le nombre de rôles actifs.
     * 
     * @return le nombre de rôles actifs
     */
    @Query("SELECT COUNT(r) FROM Role r WHERE r.isActive = true")
    long countActiveRoles();

    /**
     * Compte le nombre de rôles inactifs.
     * 
     * @return le nombre de rôles inactifs
     */
    @Query("SELECT COUNT(r) FROM Role r WHERE r.isActive = false")
    long countInactiveRoles();

    /**
     * Recherche des rôles avec leurs permissions.
     * 
     * @return la liste des rôles avec permissions chargées
     */
    @Query("SELECT r FROM Role r LEFT JOIN FETCH r.permissions")
    List<Role> findAllWithPermissions();
}
