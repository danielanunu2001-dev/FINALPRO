package com.voyageconnect.service;

import com.voyageconnect.entity.Role;

import java.util.List;
import java.util.Optional;

/**
 * Interface de service pour la gestion des rôles.
 * 
 * Fournit les opérations métier pour la création, recherche,
 * modification et gestion des rôles utilisateurs.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
public interface RoleService {

    /**
     * Crée un nouveau rôle.
     * 
     * @param role le rôle à créer
     * @return le rôle créé
     * @throws DuplicateResourceException si le rôle existe déjà
     */
    Role createRole(Role role);

    /**
     * Met à jour un rôle existant.
     * 
     * @param id l'ID du rôle
     * @param roleDetails les nouvelles informations
     * @return le rôle mis à jour
     * @throws ResourceNotFoundException si le rôle n'existe pas
     * @throws OptimisticLockingException en cas de conflit de modification
     */
    Role updateRole(Long id, Role roleDetails);

    /**
     * Recherche un rôle par son ID.
     * 
     * @param id l'ID du rôle
     * @return le rôle trouvé ou Optional.empty()
     */
    Optional<Role> findRoleById(Long id);

    /**
     * Recherche un rôle par son nom.
     * 
     * @param name le nom du rôle
     * @return le rôle trouvé ou Optional.empty()
     */
    Optional<Role> findByName(String name);

    /**
     * Retourne tous les rôles.
     * 
     * @return la liste de tous les rôles
     */
    List<Role> findAllRoles();

    /**
     * Retourne tous les rôles actifs.
     * 
     * @return la liste des rôles actifs
     */
    List<Role> findActiveRoles();

    /**
     * Supprime un rôle.
     * 
     * @param id l'ID du rôle à supprimer
     * @throws ResourceNotFoundException si le rôle n'existe pas
     * @throws BusinessRuleException si des utilisateurs ont ce rôle
     */
    void deleteRole(Long id);

    /**
     * Active ou désactive un rôle.
     * 
     * @param id l'ID du rôle
     * @param active état d'activation
     * @return le rôle mis à jour
     * @throws ResourceNotFoundException si le rôle n'existe pas
     */
    Role activateRole(Long id, boolean active);

    /**
     * Recherche des rôles par terme de recherche.
     * 
     * @param searchTerm le terme de recherche
     * @return la liste des rôles correspondants
     */
    List<Role> searchRoles(String searchTerm);

    /**
     * Compte le nombre d'utilisateurs ayant un rôle spécifique.
     * 
     * @param roleId l'ID du rôle
     * @return le nombre d'utilisateurs
     */
    long countUsersByRole(Long roleId);

    /**
     * Vérifie si un nom de rôle est disponible.
     * 
     * @param name le nom du rôle
     * @return true si disponible, false sinon
     */
    boolean isRoleNameAvailable(String name);

    /**
     * Ajoute une permission à un rôle.
     * 
     * @param roleId l'ID du rôle
     * @param permission la permission à ajouter
     * @return le rôle mis à jour
     * @throws ResourceNotFoundException si le rôle n'existe pas
     */
    Role addPermissionToRole(Long roleId, String permission);

    /**
     * Retire une permission d'un rôle.
     * 
     * @param roleId l'ID du rôle
     * @param permission la permission à retirer
     * @return le rôle mis à jour
     * @throws ResourceNotFoundException si le rôle n'existe pas
     */
    Role removePermissionFromRole(Long roleId, String permission);
}
