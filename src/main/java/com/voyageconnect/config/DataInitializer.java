package com.voyageconnect.config;

import com.voyageconnect.entity.Role;
import com.voyageconnect.entity.User;
import com.voyageconnect.service.UserService;
import com.voyageconnect.service.RoleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Initialiseur de données pour l'application.
 * 
 * Crée les données initiales (rôles, utilisateurs administrateurs)
 * au démarrage de l'application.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Configuration
public class DataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    /**
     * Initialise les données de base de l'application.
     * 
     * @param userService le service utilisateur
     * @param roleService le service des rôles
     * @return le CommandLineRunner
     */
    @Bean
    @Order(1)
    @Transactional
    public CommandLineRunner initializeData(UserService userService, RoleService roleService) {
        return args -> {
            logger.info("Initialisation des données de base...");
            
            try {
                // Créer les rôles de base
                initializeRoles(roleService);
                
                // Créer l'utilisateur administrateur
                initializeAdminUser(userService, roleService);
                
                logger.info("Initialisation des données terminée avec succès");
                
            } catch (Exception e) {
                logger.error("Erreur lors de l'initialisation des données", e);
                throw e;
            }
        };
    }

    /**
     * Initialise les rôles de base.
     * 
     * @param roleService le service des rôles
     */
    private void initializeRoles(RoleService roleService) {
        logger.info("Création des rôles de base...");
        
        // Rôle ADMIN
        if (!roleService.findByName("ADMIN").isPresent()) {
            Role adminRole = new Role();
            adminRole.setName("ADMIN");
            adminRole.setDescription("Administrateur système avec accès complet");
            adminRole.setIsActive(true);
            roleService.createRole(adminRole);
            logger.info("Rôle ADMIN créé");
        }
        
        // Rôle CLIENT
        if (!roleService.findByName("CLIENT").isPresent()) {
            Role clientRole = new Role();
            clientRole.setName("CLIENT");
            clientRole.setDescription("Client avec accès aux fonctionnalités de base");
            clientRole.setIsActive(true);
            roleService.createRole(clientRole);
            logger.info("Rôle CLIENT créé");
        }
        
        // Rôle AGENT (optionnel, pour les agents de voyage)
        if (!roleService.findByName("AGENT").isPresent()) {
            Role agentRole = new Role();
            agentRole.setName("AGENT");
            agentRole.setDescription("Agent de voyage avec accès limité à l'administration");
            agentRole.setIsActive(true);
            roleService.createRole(agentRole);
            logger.info("Rôle AGENT créé");
        }
    }

    /**
     * Initialise l'utilisateur administrateur.
     * 
     * @param userService le service utilisateur
     * @param roleService le service des rôles
     */
    private void initializeAdminUser(UserService userService, RoleService roleService) {
        logger.info("Création de l'utilisateur administrateur...");
        
        // Vérifier si l'admin existe déjà
        if (userService.findUserByUsername("admin").isPresent()) {
            logger.info("L'utilisateur administrateur existe déjà");
            return;
        }
        
        try {
            // Créer l'utilisateur administrateur
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@voyageconnect.com");
            admin.setPassword("Admin123!"); // Sera encodé automatiquement
            admin.setFirstName("Administrateur");
            admin.setLastName("VoyageConnect");
            admin.setPhoneNumber("+33612345678");
            admin.setIsActive(true);
            admin.setEmailVerified(true);
            admin.setCreatedAt(LocalDateTime.now());
            admin.setUpdatedAt(LocalDateTime.now());
            
            // Récupérer les rôles
            Set<Role> roles = new HashSet<>();
            
            Role adminRole = roleService.findByName("ADMIN")
                    .orElseThrow(() -> new RuntimeException("Rôle ADMIN non trouvé"));
            roles.add(adminRole);
            
            Role clientRole = roleService.findByName("CLIENT")
                    .orElseThrow(() -> new RuntimeException("Rôle CLIENT non trouvé"));
            roles.add(clientRole);
            
            admin.setRoles(roles);
            
            // Créer l'utilisateur
            User createdAdmin = userService.createUser(admin);
            logger.info("Utilisateur administrateur créé: {}", createdAdmin.getUsername());
            
            // Créer un utilisateur de test
            createTestUser(userService, roleService);
            
        } catch (Exception e) {
            logger.error("Erreur lors de la création de l'utilisateur administrateur", e);
            throw e;
        }
    }

    /**
     * Crée un utilisateur de test pour les démonstrations.
     * 
     * @param userService le service utilisateur
     * @param roleService le service des rôles
     */
    private void createTestUser(UserService userService, RoleService roleService) {
        logger.info("Création de l'utilisateur de test...");
        
        // Vérifier si l'utilisateur de test existe déjà
        if (userService.findUserByUsername("testuser").isPresent()) {
            logger.info("L'utilisateur de test existe déjà");
            return;
        }
        
        try {
            // Créer l'utilisateur de test
            User testUser = new User();
            testUser.setUsername("testuser");
            testUser.setEmail("test@voyageconnect.com");
            testUser.setPassword("TestUser123!"); // Sera encodé automatiquement
            testUser.setFirstName("Utilisateur");
            testUser.setLastName("Test");
            testUser.setPhoneNumber("+33687654321");
            testUser.setIsActive(true);
            testUser.setEmailVerified(true);
            testUser.setCreatedAt(LocalDateTime.now());
            testUser.setUpdatedAt(LocalDateTime.now());
            
            // Ajouter le rôle CLIENT
            Set<Role> roles = new HashSet<>();
            Role clientRole = roleService.findByName("CLIENT")
                    .orElseThrow(() -> new RuntimeException("Rôle CLIENT non trouvé"));
            roles.add(clientRole);
            
            testUser.setRoles(roles);
            
            // Créer l'utilisateur
            User createdTestUser = userService.createUser(testUser);
            logger.info("Utilisateur de test créé: {}", createdTestUser.getUsername());
            
        } catch (Exception e) {
            logger.error("Erreur lors de la création de l'utilisateur de test", e);
            // Ne pas lancer d'exception pour ne pas bloquer le démarrage
        }
    }
}
