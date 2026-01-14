package com.voyageconnect.controller.rest;

import com.voyageconnect.dto.VoyageDto;
import com.voyageconnect.dto.VoyageSearchDto;
import com.voyageconnect.dto.VoyageCreateDto;
import com.voyageconnect.dto.VoyageUpdateDto;
import com.voyageconnect.service.VoyageService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur REST pour la gestion des voyages.
 * 
 * Fournit les endpoints API pour les opérations CRUD sur les voyages,
 * la recherche avancée et les fonctionnalités de filtrage.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/voyages")
@CrossOrigin(origins = "${cors.allowed-origins}")
public class VoyageRestController {

    private final VoyageService voyageService;

    public VoyageRestController(VoyageService voyageService) {
        this.voyageService = voyageService;
    }

    /**
     * Récupère tous les voyages avec pagination.
     * 
     * @param page numéro de page (défaut: 0)
     * @param size taille de la page (défaut: 20)
     * @param sort champ de tri (défaut: startDate)
     * @param direction direction de tri (défaut: desc)
     * @return page de voyages
     */
    @GetMapping
    public ResponseEntity<Page<VoyageDto>> getAllVoyages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "startDate") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        
        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc") ? 
            Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<VoyageDto> voyages = voyageService.findAllVoyages(pageable);
        return ResponseEntity.ok(voyages);
    }

    /**
     * Récupère un voyage par son ID.
     * 
     * @param id l'ID du voyage
     * @return le voyage trouvé
     */
    @GetMapping("/{id}")
    public ResponseEntity<VoyageDto> getVoyageById(@PathVariable Long id) {
        return voyageService.findVoyageById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Crée un nouveau voyage.
     * 
     * @param voyageDto les données du voyage à créer
     * @return le voyage créé
     */
    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<VoyageDto> createVoyage(@Valid @RequestBody VoyageCreateDto voyageDto) {
        VoyageDto createdVoyage = voyageService.createVoyage(voyageDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdVoyage);
    }

    /**
     * Met à jour un voyage existant.
     * 
     * @param id l'ID du voyage à mettre à jour
     * @param voyageDto les nouvelles données du voyage
     * @return le voyage mis à jour
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<VoyageDto> updateVoyage(
            @PathVariable Long id, 
            @Valid @RequestBody VoyageUpdateDto voyageDto) {
        return voyageService.updateVoyage(id, voyageDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Supprime un voyage.
     * 
     * @param id l'ID du voyage à supprimer
     * @return réponse sans contenu
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteVoyage(@PathVariable Long id) {
        voyageService.deleteVoyage(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Recherche des voyages avec filtres avancés.
     * 
     * @param searchDto les critères de recherche
     * @param page numéro de page
     * @param size taille de la page
     * @return page de voyages correspondants
     */
    @PostMapping("/search")
    public ResponseEntity<Page<VoyageDto>> searchVoyages(
            @Valid @RequestBody VoyageSearchDto searchDto,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<VoyageDto> voyages = voyageService.searchVoyages(searchDto, pageable);
        return ResponseEntity.ok(voyages);
    }

    /**
     * Recherche simple de voyages par terme.
     * 
     * @param query le terme de recherche
     * @param page numéro de page
     * @param size taille de la page
     * @return page de voyages correspondants
     */
    @GetMapping("/search/simple")
    public ResponseEntity<Page<VoyageDto>> searchVoyagesSimple(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<VoyageDto> voyages = voyageService.searchVoyages(query, pageable);
        return ResponseEntity.ok(voyages);
    }

    /**
     * Récupère les voyages en vedette.
     * 
     * @param limit nombre maximum de résultats
     * @return liste des voyages en vedette
     */
    @GetMapping("/featured")
    public ResponseEntity<List<VoyageDto>> getFeaturedVoyages(
            @RequestParam(defaultValue = "10") int limit) {
        List<VoyageDto> voyages = voyageService.findFeaturedVoyages(limit);
        return ResponseEntity.ok(voyages);
    }

    /**
     * Récupère les voyages avec promotion.
     * 
     * @param limit nombre maximum de résultats
     * @return liste des voyages en promotion
     */
    @GetMapping("/discount")
    public ResponseEntity<List<VoyageDto>> getDiscountVoyages(
            @RequestParam(defaultValue = "10") int limit) {
        List<VoyageDto> voyages = voyageService.findVoyagesWithDiscount(limit);
        return ResponseEntity.ok(voyages);
    }

    /**
     * Récupère les voyages par destination.
     * 
     * @param destinationId l'ID de la destination
     * @param page numéro de page
     * @param size taille de la page
     * @return page de voyages pour cette destination
     */
    @GetMapping("/destination/{destinationId}")
    public ResponseEntity<Page<VoyageDto>> getVoyagesByDestination(
            @PathVariable Long destinationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<VoyageDto> voyages = voyageService.findVoyagesByDestination(destinationId, pageable);
        return ResponseEntity.ok(voyages);
    }

    /**
     * Récupère les voyages par plage de prix.
     * 
     * @param minPrice prix minimum
     * @param maxPrice prix maximum
     * @param page numéro de page
     * @param size taille de la page
     * @return page de voyages dans cette plage de prix
     */
    @GetMapping("/price-range")
    public ResponseEntity<Page<VoyageDto>> getVoyagesByPriceRange(
            @RequestParam Double minPrice,
            @RequestParam Double maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<VoyageDto> voyages = voyageService.findVoyagesByPriceRange(minPrice, maxPrice, pageable);
        return ResponseEntity.ok(voyages);
    }

    /**
     * Récupère les voyages par durée.
     * 
     * @param minDuration durée minimum
     * @param maxDuration durée maximum
     * @param page numéro de page
     * @param size taille de la page
     * @return page de voyages dans cette plage de durée
     */
    @GetMapping("/duration")
    public ResponseEntity<Page<VoyageDto>> getVoyagesByDuration(
            @RequestParam Integer minDuration,
            @RequestParam Integer maxDuration,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<VoyageDto> voyages = voyageService.findVoyagesByDuration(minDuration, maxDuration, pageable);
        return ResponseEntity.ok(voyages);
    }

    /**
     * Vérifie la disponibilité d'un voyage.
     * 
     * @param id l'ID du voyage
     * @param participants nombre de participants
     * @return true si disponible, false sinon
     */
    @GetMapping("/{id}/availability")
    public ResponseEntity<Boolean> checkAvailability(
            @PathVariable Long id,
            @RequestParam int participants) {
        boolean available = voyageService.checkAvailability(id, participants);
        return ResponseEntity.ok(available);
    }

    /**
     * Calcule le prix total pour un voyage.
     * 
     * @param id l'ID du voyage
     * @param participants nombre de participants
     * @param options options supplémentaires
     * @return prix total
     */
    @GetMapping("/{id}/price")
    public ResponseEntity<Double> calculatePrice(
            @PathVariable Long id,
            @RequestParam int participants,
            @RequestParam(required = false) List<String> options) {
        Double totalPrice = voyageService.calculateTotalPrice(id, participants, options);
        return ResponseEntity.ok(totalPrice);
    }

    /**
     * Active ou désactive un voyage.
     * 
     * @param id l'ID du voyage
     * @param active état d'activation
     * @return voyage mis à jour
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<VoyageDto> updateVoyageStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {
        return voyageService.updateVoyageStatus(id, active)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Définit un voyage comme vedette.
     * 
     * @param id l'ID du voyage
     * @param featured état vedette
     * @return voyage mis à jour
     */
    @PatchMapping("/{id}/featured")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<VoyageDto> updateVoyageFeatured(
            @PathVariable Long id,
            @RequestParam boolean featured) {
        return voyageService.updateVoyageFeatured(id, featured)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Applique une promotion à un voyage.
     * 
     * @param id l'ID du voyage
     * @param discountPercentage pourcentage de réduction
     * @return voyage mis à jour
     */
    @PatchMapping("/{id}/discount")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<VoyageDto> applyDiscount(
            @PathVariable Long id,
            @RequestParam Double discountPercentage) {
        return voyageService.applyDiscount(id, discountPercentage)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Récupère les statistiques des voyages.
     * 
     * @return statistiques
     */
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<VoyageStatsDto> getVoyageStats() {
        VoyageStatsDto stats = voyageService.getVoyageStats();
        return ResponseEntity.ok(stats);
    }

    /**
     * DTO pour les statistiques des voyages.
     */
    public static class VoyageStatsDto {
        private long totalVoyages;
        private long activeVoyages;
        private long featuredVoyages;
        private long discountedVoyages;
        private Double averagePrice;
        private Double averageDuration;

        // Getters et Setters
        public long getTotalVoyages() { return totalVoyages; }
        public void setTotalVoyages(long totalVoyages) { this.totalVoyages = totalVoyages; }

        public long getActiveVoyages() { return activeVoyages; }
        public void setActiveVoyages(long activeVoyages) { this.activeVoyages = activeVoyages; }

        public long getFeaturedVoyages() { return featuredVoyages; }
        public void setFeaturedVoyages(long featuredVoyages) { this.featuredVoyages = featuredVoyages; }

        public long getDiscountedVoyages() { return discountedVoyages; }
        public void setDiscountedVoyages(long discountedVoyages) { this.discountedVoyages = discountedVoyages; }

        public Double getAveragePrice() { return averagePrice; }
        public void setAveragePrice(Double averagePrice) { this.averagePrice = averagePrice; }

        public Double getAverageDuration() { return averageDuration; }
        public void setAverageDuration(Double averageDuration) { this.averageDuration = averageDuration; }
    }
}
