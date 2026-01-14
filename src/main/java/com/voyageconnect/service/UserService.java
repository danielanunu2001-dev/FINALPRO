package com.voyageconnect.service;

import com.voyageconnect.entity.User;
import com.voyageconnect.entity.Role;

import java.util.List;
import java.util.Optional;

/**
 * Interface de service pour la gestion des utilisateurs.
 * 
 * Fournit les opérations métier pour la création, modification,
 * recherche et suppression des utilisateurs du système.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
public interface UserService {

    /**
     * Crée un nouvel utilisateur.
     * 
     * @param user l'utilisateur à créer
     * @return l'utilisateur créé
     * @throws DuplicateResourceException si l'email ou le nom d'utilisateur existe déjà
     */
    User createUser(User user);

    /**
     * Met à jour un utilisateur existant.
     * 
     * @param id l'ID de l'utilisateur
     * @param userDetails les nouvelles informations
     * @return l'utilisateur mis à jour
     * @throws ResourceNotFoundException si l'utilisateur n'existe pas
     * @throws OptimisticLockingException en cas de conflit de modification
     */
    User updateUser(Long id, User userDetails);

    /**
     * Recherche un utilisateur par son ID.
     * 
     * @param id l'ID de l'utilisateur
     * @return l'utilisateur trouvé ou Optional.empty()
     */
    Optional<User> findUserById(Long id);

    /**
     * Recherche un utilisateur par son nom d'utilisateur.
     * 
     * @param username le nom d'utilisateur
     * @return l'utilisateur trouvé ou Optional.empty()
     */
    Optional<User> findUserByUsername(String username);

    /**
     * Recherche un utilisateur par son email.
     * 
     * @param email l'email
     * @return l'utilisateur trouvé ou Optional.empty()
     */
    Optional<User> findUserByEmail(String email);

    /**
     * Recherche un utilisateur par nom d'utilisateur ou email.
     * 
     * @param usernameOrEmail le nom d'utilisateur ou l'email
     * @return l'utilisateur trouvé ou Optional.empty()
     */
    Optional<User> findUserByUsernameOrEmail(String usernameOrEmail);

    /**
     * Retourne tous les utilisateurs.
     * 
     * @return la liste de tous les utilisateurs
     */
    List<User> findAllUsers();

    /**
     * Supprime un utilisateur.
     * 
     * @param id l'ID de l'utilisateur à supprimer
     * @throws ResourceNotFoundException si l'utilisateur n'existe pas
     */
    void deleteUser(Long id);

    /**
     * Active ou désactive un utilisateur.
     * 
     * @param id l'ID de l'utilisateur
     * @param enabled true pour activer, false pour désactiver
     * @return l'utilisateur mis à jour
     * @throws ResourceNotFoundException si l'utilisateur n'existe pas
     */
    User toggleUserStatus(Long id, boolean enabled);

    /**
     * Ajoute un rôle à un utilisateur.
     * 
     * @param userId l'ID de l'utilisateur
     * @param roleName le nom du rôle à ajouter
     * @return l'utilisateur mis à jour
     * @throws ResourceNotFoundException si l'utilisateur ou le rôle n'existe pas
     */
    User addRoleToUser(Long userId, String roleName);

    /**
     * Retire un rôle d'un utilisateur.
     * 
     * @param userId l'ID de l'utilisateur
     * @param roleName le nom du rôle à retirer
     * @return l'utilisateur mis à jour
     * @throws ResourceNotFoundException si l'utilisateur ou le rôle n'existe pas
     */
    User removeRoleFromUser(Long userId, String roleName);

    /**
     * Vérifie si un utilisateur a un rôle spécifique.
     * 
     * @param userId l'ID de l'utilisateur
     * @param roleName le nom du rôle à vérifier
     * @return true si l'utilisateur a le rôle, false sinon
     */
    boolean userHasRole(Long userId, String roleName);

    /**
     * Change le mot de passe d'un utilisateur.
     * 
     * @param userId l'ID de l'utilisateur
     * @param oldPassword l'ancien mot de passe
     * @param newPassword le nouveau mot de passe
     * @return true si le changement a réussi, false sinon
     * @throws ResourceNotFoundException si l'utilisateur n'existe pas
     * @throws BusinessRuleException si l'ancien mot de passe est incorrect
     */
    boolean changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * Réinitialise le mot de passe d'un utilisateur.
     * 
     * @param userId l'ID de l'utilisateur
     * @param newPassword le nouveau mot de passe
     * @return true si la réinitialisation a réussi, false sinon
     * @throws ResourceNotFoundException si l'utilisateur n'existe pas
     */
    boolean resetPassword(Long userId, String newPassword);

    /**
     * Compte le nombre d'utilisateurs actifs.
     * 
     * @return le nombre d'utilisateurs actifs
     */
    long countActiveUsers();

    /**
     * Recherche des utilisateurs par statut.
     * 
     * @param enabled le statut activé
     * @return la liste des utilisateurs correspondants
     */
    List<User> findUsersByStatus(boolean enabled);
}
