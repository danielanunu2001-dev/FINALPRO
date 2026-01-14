package com.voyageconnect.service.impl;

import com.voyageconnect.entity.User;
import com.voyageconnect.entity.Role;
import com.voyageconnect.exception.*;
import com.voyageconnect.repository.UserRepository;
import com.voyageconnect.repository.RoleRepository;
import com.voyageconnect.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implémentation du service de gestion des utilisateurs.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User createUser(User user) {
        // Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateResourceException("User", "email", user.getEmail());
        }

        // Vérifier si le nom d'utilisateur existe déjà
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new DuplicateResourceException("User", "username", user.getUsername());
        }

        // Encoder le mot de passe
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Assurer que l'utilisateur est activé par défaut
        if (user.getEnabled() == null) {
            user.setEnabled(true);
        }

        return userRepository.save(user);
    }

    @Override
    public User updateUser(Long id, User userDetails) {
        User user = findUserById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));

        // Mettre à jour les champs
        if (userDetails.getEmail() != null) {
            // Vérifier si le nouvel email est déjà utilisé par un autre utilisateur
            if (!user.getEmail().equals(userDetails.getEmail()) && 
                userRepository.existsByEmail(userDetails.getEmail())) {
                throw new DuplicateResourceException("User", "email", userDetails.getEmail());
            }
            user.setEmail(userDetails.getEmail());
        }

        if (userDetails.getUsername() != null) {
            // Vérifier si le nouveau nom d'utilisateur est déjà utilisé par un autre utilisateur
            if (!user.getUsername().equals(userDetails.getUsername()) && 
                userRepository.existsByUsername(userDetails.getUsername())) {
                throw new DuplicateResourceException("User", "username", userDetails.getUsername());
            }
            user.setUsername(userDetails.getUsername());
        }

        if (userDetails.getFirstName() != null) {
            user.setFirstName(userDetails.getFirstName());
        }

        if (userDetails.getLastName() != null) {
            user.setLastName(userDetails.getLastName());
        }

        if (userDetails.getPhoneNumber() != null) {
            user.setPhoneNumber(userDetails.getPhoneNumber());
        }

        if (userDetails.getEnabled() != null) {
            user.setEnabled(userDetails.getEnabled());
        }

        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findUserById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findUserByUsernameOrEmail(String usernameOrEmail) {
        return userRepository.findByUsernameOrEmail(usernameOrEmail);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public void deleteUser(Long id) {
        User user = findUserById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        
        userRepository.delete(user);
    }

    @Override
    public User toggleUserStatus(Long id, boolean enabled) {
        User user = findUserById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        
        user.setEnabled(enabled);
        return userRepository.save(user);
    }

    @Override
    public User addRoleToUser(Long userId, String roleName) {
        User user = findUserById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role", roleName));
        
        if (!user.getRoles().contains(role)) {
            user.addRole(role);
            return userRepository.save(user);
        }
        
        return user; // Le rôle est déjà assigné
    }

    @Override
    public User removeRoleFromUser(Long userId, String roleName) {
        User user = findUserById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role", roleName));
        
        if (user.getRoles().contains(role)) {
            user.removeRole(role);
            return userRepository.save(user);
        }
        
        return user; // Le rôle n'est pas assigné
    }

    @Override
    @Transactional(readOnly = true)
    public boolean userHasRole(Long userId, String roleName) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return false;
        }
        
        return userOpt.get().getRoles().stream()
                .anyMatch(role -> role.getName().equals(roleName));
    }

    @Override
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = findUserById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        // Vérifier l'ancien mot de passe
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessRuleException("Ancien mot de passe incorrect");
        }
        
        // Mettre à jour le mot de passe
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        return true;
    }

    @Override
    public boolean resetPassword(Long userId, String newPassword) {
        User user = findUserById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        // Mettre à jour le mot de passe sans vérifier l'ancien
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveUsers() {
        return userRepository.countActiveUsers();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findUsersByStatus(boolean enabled) {
        return userRepository.findByEnabled(enabled);
    }
}
