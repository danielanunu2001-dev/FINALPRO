package com.voyageconnect.controller;

import com.voyageconnect.entity.Voyage;
import com.voyageconnect.entity.Destination;
import com.voyageconnect.service.VoyageService;
import com.voyageconnect.service.DestinationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Contrôleur principal pour la page d'accueil.
 * 
 * Gère l'affichage de la page d'accueil avec les voyages en vedette,
 * les destinations populaires et la recherche rapide.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Controller
public class HomeController {

    private final VoyageService voyageService;
    private final DestinationService destinationService;

    public HomeController(VoyageService voyageService, DestinationService destinationService) {
        this.voyageService = voyageService;
        this.destinationService = destinationService;
    }

    /**
     * Affiche la page d'accueil.
     * 
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/")
    public String home(Model model) {
        // Ajouter les voyages en vedette
        List<Voyage> featuredVoyages = voyageService.findFeaturedVoyages();
        model.addAttribute("featuredVoyages", featuredVoyages);

        // Ajouter les voyages récents
        List<Voyage> recentVoyages = voyageService.findAllActiveVoyages().stream()
                .limit(6)
                .toList();
        model.addAttribute("recentVoyages", recentVoyages);

        // Ajouter les destinations populaires
        List<Destination> popularDestinations = destinationService.findPopularDestinations();
        model.addAttribute("popularDestinations", popularDestinations);

        // Ajouter les voyages en promotion
        List<Voyage> discountVoyages = voyageService.findVoyagesWithDiscount();
        model.addAttribute("discountVoyages", discountVoyages);

        return "index";
    }

    /**
     * Recherche rapide depuis la page d'accueil.
     * 
     * @param query le terme de recherche
     * @param model le modèle Spring MVC
     * @return redirection vers la page de recherche avec les résultats
     */
    @GetMapping("/search")
    public String quickSearch(@RequestParam("q") String query, Model model) {
        return "redirect:/search/voyages?q=" + query;
    }

    /**
     * Page à propos.
     * 
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/about")
    public String about(Model model) {
        return "about";
    }

    /**
     * Page de contact.
     * 
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/contact")
    public String contact(Model model) {
        return "contact";
    }

    /**
     * Page FAQ.
     * 
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/faq")
    public String faq(Model model) {
        return "faq";
    }

    /**
     * Page des conditions générales.
     * 
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/terms")
    public String terms(Model model) {
        return "terms";
    }

    /**
     * Page de politique de confidentialité.
     * 
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/privacy")
    public String privacy(Model model) {
        return "privacy";
    }
}
