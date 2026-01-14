package com.voyageconnect.controller.rest;

import com.voyageconnect.dto.ReservationDto;
import com.voyageconnect.dto.ReservationCreateDto;
import com.voyageconnect.dto.ReservationUpdateDto;
import com.voyageconnect.dto.BookingSearchDto;
import com.voyageconnect.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur REST pour la gestion des réservations.
 * 
 * Fournit les endpoints API pour les opérations CRUD sur les réservations,
 * la gestion des paiements et le suivi des commandes.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/v1/bookings")
@CrossOrigin(origins = "${cors.allowed-origins}")
public class BookingRestController {

    private final BookingService bookingService;

    public BookingRestController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /**
     * Récupère toutes les réservations de l'utilisateur authentifié.
     * 
     * @param authentication l'authentification Spring Security
     * @param page numéro de page (défaut: 0)
     * @param size taille de la page (défaut: 20)
     * @param sort champ de tri (défaut: bookingDate)
     * @param direction direction de tri (défaut: desc)
     * @return page de réservations
     */
    @GetMapping
    @PreAuthorize("hasRole('ROLE_CLIENT')")
    public ResponseEntity<Page<ReservationDto>> getUserBookings(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "bookingDate") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        
        String username = authentication.getName();
        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc") ? 
            Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<ReservationDto> bookings = bookingService.findUserBookings(username, pageable);
        return ResponseEntity.ok(bookings);
    }

    /**
     * Récupère toutes les réservations (admin uniquement).
     * 
     * @param page numéro de page
     * @param size taille de la page
     * @param sort champ de tri
     * @param direction direction de tri
     * @return page de toutes les réservations
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Page<ReservationDto>> getAllBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "bookingDate") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        
        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc") ? 
            Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<ReservationDto> bookings = bookingService.findAllBookings(pageable);
        return ResponseEntity.ok(bookings);
    }

    /**
     * Récupère une réservation par son ID.
     * 
     * @param id l'ID de la réservation
     * @param authentication l'authentification Spring Security
     * @return la réservation trouvée
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_CLIENT')")
    public ResponseEntity<ReservationDto> getBookingById(
            @PathVariable Long id,
            Authentication authentication) {
        
        String username = authentication.getName();
        return bookingService.findBookingByIdAndUser(id, username)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Crée une nouvelle réservation.
     * 
     * @param bookingDto les données de la réservation
     * @param authentication l'authentification Spring Security
     * @return la réservation créée
     */
    @PostMapping
    @PreAuthorize("hasRole('ROLE_CLIENT')")
    public ResponseEntity<ReservationDto> createBooking(
            @Valid @RequestBody ReservationCreateDto bookingDto,
            Authentication authentication) {
        
        String username = authentication.getName();
        ReservationDto createdBooking = bookingService.createBooking(bookingDto, username);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdBooking);
    }

    /**
     * Met à jour une réservation existante.
     * 
     * @param id l'ID de la réservation
     * @param bookingDto les nouvelles données
     * @param authentication l'authentification Spring Security
     * @return la réservation mise à jour
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_CLIENT')")
    public ResponseEntity<ReservationDto> updateBooking(
            @PathVariable Long id,
            @Valid @RequestBody ReservationUpdateDto bookingDto,
            Authentication authentication) {
        
        String username = authentication.getName();
        return bookingService.updateBooking(id, bookingDto, username)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Annule une réservation.
     * 
     * @param id l'ID de la réservation
     * @param authentication l'authentification Spring Security
     * @return réservation mise à jour
     */
    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ROLE_CLIENT')")
    public ResponseEntity<ReservationDto> cancelBooking(
            @PathVariable Long id,
            Authentication authentication) {
        
        String username = authentication.getName();
        return bookingService.cancelBooking(id, username)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Confirme une réservation (admin uniquement).
     * 
     * @param id l'ID de la réservation
     * @return réservation mise à jour
     */
    @PatchMapping("/{id}/confirm")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<ReservationDto> confirmBooking(@PathVariable Long id) {
        return bookingService.confirmBooking(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Recherche des réservations avec filtres.
     * 
     * @param searchDto les critères de recherche
     * @param page numéro de page
     * @param size taille de la page
     * @param authentication l'authentification Spring Security
     * @return page de réservations correspondantes
     */
    @PostMapping("/search")
    @PreAuthorize("hasRole('ROLE_CLIENT')")
    public ResponseEntity<Page<ReservationDto>> searchBookings(
            @Valid @RequestBody BookingSearchDto searchDto,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        
        String username = authentication.getName();
        Pageable pageable = PageRequest.of(page, size);
        Page<ReservationDto> bookings = bookingService.searchBookings(searchDto, username, pageable);
        return ResponseEntity.ok(bookings);
    }

    /**
     * Récupère les réservations par statut.
     * 
     * @param status le statut des réservations
     * @param page numéro de page
     * @param size taille de la page
     * @param authentication l'authentification Spring Security
     * @return page de réservations avec ce statut
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ROLE_CLIENT')")
    public ResponseEntity<Page<ReservationDto>> getBookingsByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        
        String username = authentication.getName();
        Pageable pageable = PageRequest.of(page, size);
        Page<ReservationDto> bookings = bookingService.findBookingsByStatus(status, username, pageable);
        return ResponseEntity.ok(bookings);
    }

    /**
     * Récupère les réservations par voyage.
     * 
     * @param voyageId l'ID du voyage
     * @param page numéro de page
     * @param size taille de la page
     * @param authentication l'authentification Spring Security
     * @return page de réservations pour ce voyage
     */
    @GetMapping("/voyage/{voyageId}")
    @PreAuthorize("hasRole('ROLE_CLIENT')")
    public ResponseEntity<Page<ReservationDto>> getBookingsByVoyage(
            @PathVariable Long voyageId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        
        String username = authentication.getName();
        Pageable pageable = PageRequest.of(page, size);
        Page<ReservationDto> bookings = bookingService.findBookingsByVoyage(voyageId, username, pageable);
        return ResponseEntity.ok(bookings);
    }

    /**
     * Récupère les réservations récentes.
     * 
     * @param limit nombre maximum de résultats
     * @param authentication l'authentification Spring Security
     * @return liste des réservations récentes
     */
    @GetMapping("/recent")
    @PreAuthorize("hasRole('ROLE_CLIENT')")
    public ResponseEntity<List<ReservationDto>> getRecentBookings(
            @RequestParam(defaultValue = "5") int limit,
            Authentication authentication) {
        
        String username = authentication.getName();
        List<ReservationDto> bookings = bookingService.findRecentBookings(username, limit);
        return ResponseEntity.ok(bookings);
    }

    /**
     * Récupère les réservations à venir.
     * 
     * @param page numéro de page
     * @param size taille de la page
     * @param authentication l'authentification Spring Security
     * @return page des réservations à venir
     */
    @GetMapping("/upcoming")
    @PreAuthorize("hasRole('ROLE_CLIENT')")
    public ResponseEntity<Page<ReservationDto>> getUpcomingBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        
        String username = authentication.getName();
        Pageable pageable = PageRequest.of(page, size);
        Page<ReservationDto> bookings = bookingService.findUpcomingBookings(username, pageable);
        return ResponseEntity.ok(bookings);
    }

    /**
     * Récupère les réservations passées.
     * 
     * @param page numéro de page
     * @param size taille de la page
     * @param authentication l'authentification Spring Security
     * @return page des réservations passées
     */
    @GetMapping("/past")
    @PreAuthorize("hasRole('ROLE_CLIENT')")
    public ResponseEntity<Page<ReservationDto>> getPastBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        
        String username = authentication.getName();
        Pageable pageable = PageRequest.of(page, size);
        Page<ReservationDto> bookings = bookingService.findPastBookings(username, pageable);
        return ResponseEntity.ok(bookings);
    }

    /**
     * Vérifie si une réservation peut être annulée.
     * 
     * @param id l'ID de la réservation
     * @param authentication l'authentification Spring Security
     * @return true si annulable, false sinon
     */
    @GetMapping("/{id}/cancellable")
    @PreAuthorize("hasRole('ROLE_CLIENT')")
    public ResponseEntity<Boolean> isCancellable(
            @PathVariable Long id,
            Authentication authentication) {
        
        String username = authentication.getName();
        boolean cancellable = bookingService.isBookingCancellable(id, username);
        return ResponseEntity.ok(cancellable);
    }

    /**
     * Calcule les frais d'annulation.
     * 
     * @param id l'ID de la réservation
     * @param authentication l'authentification Spring Security
     * @return montant des frais d'annulation
     */
    @GetMapping("/{id}/cancellation-fee")
    @PreAuthorize("hasRole('ROLE_CLIENT')")
    public ResponseEntity<Double> getCancellationFee(
            @PathVariable Long id,
            Authentication authentication) {
        
        String username = authentication.getName();
        Double fee = bookingService.calculateCancellationFee(id, username);
        return ResponseEntity.ok(fee);
    }

    /**
     * Récupère les statistiques des réservations (admin uniquement).
     * 
     * @return statistiques des réservations
     */
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<BookingStatsDto> getBookingStats() {
        BookingStatsDto stats = bookingService.getBookingStats();
        return ResponseEntity.ok(stats);
    }

    /**
     * Exporte les réservations au format CSV (admin uniquement).
     * 
     * @param searchDto critères de recherche optionnels
     * @return fichier CSV
     */
    @PostMapping("/export")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<byte[]> exportBookings(
            @RequestBody(required = false) BookingSearchDto searchDto) {
        
        byte[] csvData = bookingService.exportBookingsToCsv(searchDto);
        return ResponseEntity.ok()
                .header("Content-Type", "text/csv")
                .header("Content-Disposition", "attachment; filename=bookings.csv")
                .body(csvData);
    }

    /**
     * DTO pour les statistiques des réservations.
     */
    public static class BookingStatsDto {
        private long totalBookings;
        private long pendingBookings;
        private long confirmedBookings;
        private long cancelledBookings;
        private Double totalRevenue;
        private Double averageBookingValue;
        private long bookingsThisMonth;
        private long bookingsThisYear;

        // Getters et Setters
        public long getTotalBookings() { return totalBookings; }
        public void setTotalBookings(long totalBookings) { this.totalBookings = totalBookings; }

        public long getPendingBookings() { return pendingBookings; }
        public void setPendingBookings(long pendingBookings) { this.pendingBookings = pendingBookings; }

        public long getConfirmedBookings() { return confirmedBookings; }
        public void setConfirmedBookings(long confirmedBookings) { this.confirmedBookings = confirmedBookings; }

        public long getCancelledBookings() { return cancelledBookings; }
        public void setCancelledBookings(long cancelledBookings) { this.cancelledBookings = cancelledBookings; }

        public Double getTotalRevenue() { return totalRevenue; }
        public void setTotalRevenue(Double totalRevenue) { this.totalRevenue = totalRevenue; }

        public Double getAverageBookingValue() { return averageBookingValue; }
        public void setAverageBookingValue(Double averageBookingValue) { this.averageBookingValue = averageBookingValue; }

        public long getBookingsThisMonth() { return bookingsThisMonth; }
        public void setBookingsThisMonth(long bookingsThisMonth) { this.bookingsThisMonth = bookingsThisMonth; }

        public long getBookingsThisYear() { return bookingsThisYear; }
        public void setBookingsThisYear(long bookingsThisYear) { this.bookingsThisYear = bookingsThisYear; }
    }
}
