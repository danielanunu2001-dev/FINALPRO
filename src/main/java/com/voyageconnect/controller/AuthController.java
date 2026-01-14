package com.voyageconnect.controller;

import com.voyageconnect.entity.User;
import com.voyageconnect.dto.UserRegistrationDto;
import com.voyageconnect.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Contrôleur pour l'authentification et la gestion des comptes utilisateurs.
 * 
 * Gère l'inscription, la connexion, la déconnexion et le profil utilisateur.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Affiche la page de connexion.
     * 
     * @param model le modèle Spring MVC
     * @param error paramètre d'erreur
     * @param logout paramètre de déconnexion
     * @return le nom de la vue JSP
     */
    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error,
                       @RequestParam(value = "logout", required = false) String logout,
                       Model model) {

        // Si l'utilisateur est déjà authentifié, rediriger vers l'accueil
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }

        if (error != null) {
            model.addAttribute("error", "Nom d'utilisateur ou mot de passe incorrect");
        }

        if (logout != null) {
            model.addAttribute("message", "Vous avez été déconnecté avec succès");
        }

        return "auth/login";
    }

    /**
     * Affiche la page d'inscription.
     * 
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        // Si l'utilisateur est déjà authentifié, rediriger vers l'accueil
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }

        model.addAttribute("user", new UserRegistrationDto());
        return "auth/register";
    }

    /**
     * Traite le formulaire d'inscription.
     * 
     * @param userDto les données d'inscription
     * @param result les résultats de validation
     * @param model le modèle Spring MVC
     * @return redirection ou vue avec erreurs
     */
    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") UserRegistrationDto userDto,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {

        // Valider la confirmation du mot de passe
        if (!userDto.getPassword().equals(userDto.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "password.mismatch", "Les mots de passe ne correspondent pas");
        }

        if (result.hasErrors()) {
            return "auth/register";
        }

        try {
            // Créer l'utilisateur
            User user = new User();
            user.setUsername(userDto.getUsername());
            user.setEmail(userDto.getEmail());
            user.setPassword(userDto.getPassword());
            user.setFirstName(userDto.getFirstName());
            user.setLastName(userDto.getLastName());
            user.setPhoneNumber(userDto.getPhoneNumber());

            User createdUser = userService.createUser(user);

            // Ajouter le rôle CLIENT par défaut
            userService.addRoleToUser(createdUser.getId(), "ROLE_CLIENT");

            redirectAttributes.addFlashAttribute("success", 
                "Votre compte a été créé avec succès. Vous pouvez maintenant vous connecter.");
            return "redirect:/auth/login?registered";

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }

    /**
     * Affiche la page de profil utilisateur.
     * 
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/profile")
    public String profile(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        User user = userService.findUserByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé: " + username));

        model.addAttribute("user", user);
        return "auth/profile";
    }

    /**
     * Traite la mise à jour du profil.
     * 
     * @param user les données mises à jour
     * @param result les résultats de validation
     * @param model le modèle Spring MVC
     * @return redirection ou vue avec erreurs
     */
    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("user") User user,
                               BindingResult result,
                               Model model,
                               RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "auth/profile";
        }

        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();

            User existingUser = userService.findUserByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé: " + username));

            // Mettre à jour les informations
            existingUser.setFirstName(user.getFirstName());
            existingUser.setLastName(user.getLastName());
            existingUser.setPhoneNumber(user.getPhoneNumber());

            userService.updateUser(existingUser.getId(), existingUser);

            redirectAttributes.addFlashAttribute("success", "Votre profil a été mis à jour avec succès");
            return "redirect:/auth/profile";

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/profile";
        }
    }

    /**
     * Affiche la page de changement de mot de passe.
     * 
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/change-password")
    public String showChangePasswordForm(Model model) {
        model.addAttribute("passwordForm", new PasswordChangeForm());
        return "auth/change-password";
    }

    /**
     * Traite le changement de mot de passe.
     * 
     * @param passwordForm le formulaire de changement de mot de passe
     * @param result les résultats de validation
     * @param model le modèle Spring MVC
     * @return redirection ou vue avec erreurs
     */
    @PostMapping("/change-password")
    public String changePassword(@Valid @ModelAttribute("passwordForm") PasswordChangeForm passwordForm,
                                 BindingResult result,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "auth/change-password";
        }

        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();

            User user = userService.findUserByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé: " + username));

            boolean success = userService.changePassword(user.getId(), 
                    passwordForm.getCurrentPassword(), passwordForm.getNewPassword());

            if (success) {
                redirectAttributes.addFlashAttribute("success", "Votre mot de passe a été changé avec succès");
                return "redirect:/auth/profile";
            } else {
                model.addAttribute("error", "L'ancien mot de passe est incorrect");
                return "auth/change-password";
            }

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/change-password";
        }
    }

    /**
     * Formulaire de changement de mot de passe.
     */
    public static class PasswordChangeForm {
        private String currentPassword;
        private String newPassword;
        private String confirmPassword;

        // Getters et Setters
        public String getCurrentPassword() {
            return currentPassword;
        }

        public void setCurrentPassword(String currentPassword) {
            this.currentPassword = currentPassword;
        }

        public String getNewPassword() {
            return newPassword;
        }

        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }

        public String getConfirmPassword() {
            return confirmPassword;
        }

        public void setConfirmPassword(String confirmPassword) {
            this.confirmPassword = confirmPassword;
        }
    }
}
