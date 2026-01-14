package com.voyageconnect.service.impl;

import com.voyageconnect.entity.Role;
import com.voyageconnect.exception.*;
import com.voyageconnect.repository.RoleRepository;
import com.voyageconnect.repository.UserRepository;
import com.voyageconnect.service.RoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.HashSet;

/**
 * Implémentation du service de gestion des rôles.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Service
@Transactional
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;

    public RoleServiceImpl(RoleRepository roleRepository, UserRepository userRepository) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Role createRole(Role role) {
        // Vérifier si le rôle existe déjà
        Optional<Role> existing = roleRepository.findByName(role.getName());
        if (existing.isPresent()) {
            throw new DuplicateResourceException("Role", "name", role.getName());
        }

        // Initialiser les permissions si nécessaire
        if (role.getPermissions() == null) {
            role.setPermissions(new HashSet<>());
        }

        return roleRepository.save(role);
    }

    @Override
    public Role updateRole(Long id, Role roleDetails) {
        Role role = findRoleById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role", id));

        // Mettre à jour les champs
        if (roleDetails.getName() != null && !roleDetails.getName().equals(role.getName())) {
            // Vérifier si le nouveau nom est disponible
            if (roleRepository.findByName(roleDetails.getName()).isPresent()) {
                throw new DuplicateResourceException("Role", "name", roleDetails.getName());
            }
            role.setName(roleDetails.getName());
        }

        if (roleDetails.getDescription() != null) {
            role.setDescription(roleDetails.getDescription());
        }

        if (roleDetails.getIsActive() != null) {
            role.setIsActive(roleDetails.getIsActive());
        }

        if (roleDetails.getPermissions() != null) {
            role.setPermissions(roleDetails.getPermissions());
        }

        return roleRepository.save(role);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Role> findRoleById(Long id) {
        return roleRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Role> findByName(String name) {
        return roleRepository.findByName(name);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Role> findAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Role> findActiveRoles() {
        return roleRepository.findByIsActiveTrue();
    }

    @Override
    public void deleteRole(Long id) {
        Role role = findRoleById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role", id));

        // Vérifier s'il y a des utilisateurs avec ce rôle
        long userCount = userRepository.countByRoleId(id);
        if (userCount > 0) {
            throw new BusinessRuleException("Impossible de supprimer un rôle utilisé par des utilisateurs");
        }

        roleRepository.delete(role);
    }

    @Override
    public Role activateRole(Long id, boolean active) {
        Role role = findRoleById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role", id));

        role.setIsActive(active);
        return roleRepository.save(role);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Role> searchRoles(String searchTerm) {
        return roleRepository.findByNameContainingIgnoreCase(searchTerm);
    }

    @Override
    @Transactional(readOnly = true)
    public long countUsersByRole(Long roleId) {
        return userRepository.countByRoleId(roleId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isRoleNameAvailable(String name) {
        return !roleRepository.findByName(name).isPresent();
    }

    @Override
    public Role addPermissionToRole(Long roleId, String permission) {
        Role role = findRoleById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", roleId));

        if (role.getPermissions() == null) {
            role.setPermissions(new HashSet<>());
        }

        role.getPermissions().add(permission);
        return roleRepository.save(role);
    }

    @Override
    public Role removePermissionFromRole(Long roleId, String permission) {
        Role role = findRoleById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", roleId));

        if (role.getPermissions() != null) {
            role.getPermissions().remove(permission);
        }

        return roleRepository.save(role);
    }
}
