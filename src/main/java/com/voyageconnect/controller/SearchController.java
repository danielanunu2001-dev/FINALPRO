package com.voyageconnect.controller;

import com.voyageconnect.entity.Voyage;
import com.voyageconnect.entity.Destination;
import com.voyageconnect.service.VoyageService;
import com.voyageconnect.service.DestinationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Contrôleur pour la recherche de voyages et destinations.
 * 
 * Gère l'affichage des résultats de recherche avec filtres,
 * pagination et tri.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Controller
@RequestMapping("/search")
public class SearchController {

    private final VoyageService voyageService;
    private final DestinationService destinationService;

    public SearchController(VoyageService voyageService, DestinationService destinationService) {
        this.voyageService = voyageService;
        this.destinationService = destinationService;
    }

    /**
     * Affiche la page de recherche de voyages.
     * 
     * @param query terme de recherche (optionnel)
     * @param destinationId ID de destination (optionnel)
     * @param minPrice prix minimum (optionnel)
     * @param maxPrice prix maximum (optionnel)
     * @param difficultyLevel niveau de difficulté (optionnel)
     * @param minDuration durée minimum (optionnel)
     * @param maxDuration durée maximum (optionnel)
     * @param sortBy critère de tri (optionnel)
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/voyages")
    public String searchVoyages(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(name = "destination", required = false) Long destinationId,
            @RequestParam(name = "minPrice", required = false) BigDecimal minPrice,
            @RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice,
            @RequestParam(name = "difficulty", required = false) String difficultyLevel,
            @RequestParam(name = "minDuration", required = false) Integer minDuration,
            @RequestParam(name = "maxDuration", required = false) Integer maxDuration,
            @RequestParam(name = "sort", defaultValue = "date") String sortBy,
            Model model) {

        List<Voyage> voyages;
        
        // Si nous avons des filtres, utiliser la recherche avancée
        if (destinationId != null || minPrice != null || maxPrice != null || 
            difficultyLevel != null || minDuration != null || maxDuration != null) {
            voyages = voyageService.searchVoyagesWithFilters(
                destinationId, minPrice, maxPrice, difficultyLevel, minDuration, maxDuration);
        } else if (query != null && !query.trim().isEmpty()) {
            // Recherche par terme
            voyages = voyageService.searchVoyages(query.trim());
        } else {
            // Afficher tous les voyages actifs
            voyages = voyageService.findAllActiveVoyages();
        }

        // Appliquer le tri
        voyages = sortVoyages(voyages, sortBy);

        // Ajouter les destinations pour le filtre
        List<Destination> destinations = destinationService.findAllDestinations();
        model.addAttribute("destinations", destinations);

        // Ajouter les paramètres de recherche
        model.addAttribute("voyages", voyages);
        model.addAttribute("query", query);
        model.addAttribute("selectedDestination", destinationId);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("difficultyLevel", difficultyLevel);
        model.addAttribute("minDuration", minDuration);
        model.addAttribute("maxDuration", maxDuration);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("totalResults", voyages.size());

        return "search/list";
    }

    /**
     * Affiche les détails d'un voyage.
     * 
     * @param id l'ID du voyage
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/voyages/{id}")
    public String voyageDetails(@PathVariable Long id, Model model) {
        Voyage voyage = voyageService.findVoyageById(id)
                .orElseThrow(() -> new RuntimeException("Voyage non trouvé: " + id));

        // Vérifier que le voyage est actif
        if (!voyage.getIsActive()) {
            return "redirect:/search/voyages";
        }

        model.addAttribute("voyage", voyage);
        
        // Ajouter les voyages similaires (même destination)
        List<Voyage> similarVoyages = voyageService.findVoyagesByDestination(voyage.getDestination().getId())
                .stream()
                .filter(v -> v.getIsActive() && !v.getId().equals(id))
                .limit(4)
                .toList();
        model.addAttribute("similarVoyages", similarVoyages);

        return "search/details";
    }

    /**
     * Affiche la liste des destinations.
     * 
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/destinations")
    public String listDestinations(Model model) {
        List<Destination> destinations = destinationService.findAllDestinations();
        model.addAttribute("destinations", destinations);
        return "search/destinations";
    }

    /**
     * Affiche les détails d'une destination.
     * 
     * @param id l'ID de la destination
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/destinations/{id}")
    public String destinationDetails(@PathVariable Long id, Model model) {
        Destination destination = destinationService.findDestinationById(id)
                .orElseThrow(() -> new RuntimeException("Destination non trouvée: " + id));

        model.addAttribute("destination", destination);

        // Ajouter les voyages pour cette destination
        List<Voyage> voyages = voyageService.findVoyagesByDestination(id)
                .stream()
                .filter(Voyage::getIsActive)
                .toList();
        model.addAttribute("voyages", voyages);

        return "search/destination-details";
    }

    /**
     * API endpoint pour la recherche AJAX.
     * 
     * @param query terme de recherche
     * @return liste des voyages correspondants (format JSON)
     */
    @GetMapping("/api/voyages")
    @ResponseBody
    public List<Voyage> searchVoyagesAjax(@RequestParam("q") String query) {
        if (query == null || query.trim().isEmpty()) {
            return voyageService.findAllActiveVoyages().stream().limit(10).toList();
        }
        return voyageService.searchVoyages(query.trim());
    }

    /**
     * API endpoint pour les suggestions de recherche.
     * 
     * @param query début du terme de recherche
     * @return liste des suggestions
     */
    @GetMapping("/api/suggestions")
    @ResponseBody
    public List<String> searchSuggestions(@RequestParam("q") String query) {
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }

        // TODO: Implémenter la logique de suggestions
        // Pour l'instant, retourner des suggestions basiques
        return List.of(
            query + " Paris",
            query + " Tokyo",
            query + " New York",
            "Voyage " + query,
            "Circuit " + query
        );
    }

    /**
     * Applique le tri à la liste des voyages.
     * 
     * @param voyages la liste à trier
     * @param sortBy le critère de tri
     * @return la liste triée
     */
    private List<Voyage> sortVoyages(List<Voyage> voyages, String sortBy) {
        return switch (sortBy) {
            case "price-asc" -> voyages.stream()
                    .sorted((v1, v2) -> v1.getPrice().compareTo(v2.getPrice()))
                    .toList();
            case "price-desc" -> voyages.stream()
                    .sorted((v1, v2) -> v2.getPrice().compareTo(v1.getPrice()))
                    .toList();
            case "duration-asc" -> voyages.stream()
                    .sorted((v1, v2) -> v1.getDurationDays().compareTo(v2.getDurationDays()))
                    .toList();
            case "duration-desc" -> voyages.stream()
                    .sorted((v1, v2) -> v2.getDurationDays().compareTo(v1.getDurationDays()))
                    .toList();
            case "rating" -> voyages.stream()
                    .filter(v -> v.getRating() != null)
                    .sorted((v1, v2) -> v2.getRating().compareTo(v1.getRating()))
                    .toList();
            case "discount" -> voyages.stream()
                    .filter(Voyage::hasDiscount)
                    .sorted((v1, v2) -> v2.getDiscountPercentage().compareTo(v1.getDiscountPercentage()))
                    .toList();
            default -> // date (par défaut)
                    voyages.stream()
                    .sorted((v1, v2) -> v2.getStartDate().compareTo(v1.getStartDate()))
                    .toList();
        };
    }
}
