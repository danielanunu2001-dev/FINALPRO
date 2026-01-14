package com.voyageconnect.controller;

import com.voyageconnect.entity.Voyage;
import com.voyageconnect.entity.Hotel;
import com.voyageconnect.entity.Flight;
import com.voyageconnect.entity.Destination;
import com.voyageconnect.service.VoyageService;
import com.voyageconnect.service.HotelService;
import com.voyageconnect.service.FlightService;
import com.voyageconnect.service.DestinationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur pour l'affichage des détails des services.
 * 
 * Gère l'affichage détaillé des voyages, hôtels, vols et destinations
 * avec informations complètes et recommandations.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Controller
@RequestMapping("/details")
public class DetailsController {

    private final VoyageService voyageService;
    private final HotelService hotelService;
    private final FlightService flightService;
    private final DestinationService destinationService;

    public DetailsController(VoyageService voyageService, 
                           HotelService hotelService,
                           FlightService flightService,
                           DestinationService destinationService) {
        this.voyageService = voyageService;
        this.hotelService = hotelService;
        this.flightService = flightService;
        this.destinationService = destinationService;
    }

    /**
     * Affiche les détails d'un voyage.
     * 
     * @param id l'ID du voyage
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/voyage/{id}")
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

        // Ajouter les autres voyages de la même destination
        List<Voyage> destinationVoyages = voyageService.findVoyagesByDestination(voyage.getDestination().getId())
                .stream()
                .filter(v -> v.getIsActive() && !v.getId().equals(id))
                .limit(6)
                .toList();
        model.addAttribute("destinationVoyages", destinationVoyages);

        return "details/voyage";
    }

    /**
     * Affiche les détails d'un hôtel.
     * 
     * @param id l'ID de l'hôtel
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/hotel/{id}")
    public String hotelDetails(@PathVariable Long id, Model model) {
        Hotel hotel = hotelService.findHotelById(id)
                .orElseThrow(() -> new RuntimeException("Hôtel non trouvé: " + id));

        model.addAttribute("hotel", hotel);

        // Ajouter les hôtels similaires (même destination)
        List<Hotel> similarHotels = hotelService.findHotelsByDestination(hotel.getDestination().getId())
                .stream()
                .filter(h -> !h.getId().equals(id))
                .limit(4)
                .toList();
        model.addAttribute("similarHotels", similarHotels);

        // Ajouter les voyages qui incluent cet hôtel
        List<Voyage> hotelVoyages = voyageService.findVoyagesByHotelId(id)
                .stream()
                .filter(Voyage::getIsActive)
                .limit(4)
                .toList();
        model.addAttribute("hotelVoyages", hotelVoyages);

        return "details/hotel";
    }

    /**
     * Affiche les détails d'un vol.
     * 
     * @param id l'ID du vol
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/flight/{id}")
    public String flightDetails(@PathVariable Long id, Model model) {
        Flight flight = flightService.findFlightById(id)
                .orElseThrow(() -> new RuntimeException("Vol non trouvé: " + id));

        model.addAttribute("flight", flight);

        // Ajouter les vols similaires (même destination)
        List<Flight> similarFlights = flightService.findFlightsByDestination(flight.getDestination().getId())
                .stream()
                .filter(f -> !f.getId().equals(id))
                .limit(4)
                .toList();
        model.addAttribute("similarFlights", similarFlights);

        // Ajouter les voyages qui incluent ce vol
        List<Voyage> flightVoyages = voyageService.findVoyagesByFlightId(id)
                .stream()
                .filter(Voyage::getIsActive)
                .limit(4)
                .toList();
        model.addAttribute("flightVoyages", flightVoyages);

        return "details/flight";
    }

    /**
     * Affiche les détails d'une destination.
     * 
     * @param id l'ID de la destination
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/destination/{id}")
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

        // Ajouter les hôtels pour cette destination
        List<Hotel> hotels = hotelService.findHotelsByDestination(id)
                .stream()
                .filter(Hotel::isAvailable)
                .toList();
        model.addAttribute("hotels", hotels);

        // Ajouter les vols pour cette destination
        List<Flight> flights = flightService.findFlightsByDestination(id)
                .stream()
                .filter(Flight::isAvailable)
                .toList();
        model.addAttribute("flights", flights);

        // Ajouter les destinations similaires (même pays)
        List<Destination> similarDestinations = destinationService.findDestinationsByCountry(destination.getCountry())
                .stream()
                .filter(d -> !d.getId().equals(id))
                .limit(4)
                .toList();
        model.addAttribute("similarDestinations", similarDestinations);

        return "details/destination";
    }

    /**
     * Vérifie la disponibilité d'un voyage (AJAX).
     * 
     * @param id l'ID du voyage
     * @param participants le nombre de participants
     * @return true si disponible, false sinon
     */
    @GetMapping("/voyage/{id}/availability")
    @ResponseBody
    public boolean checkVoyageAvailability(@PathVariable Long id, @RequestParam int participants) {
        try {
            return voyageService.checkAvailability(id, participants);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Calcule le prix d'un voyage (AJAX).
     * 
     * @param id l'ID du voyage
     * @param participants le nombre de participants
     * @param options les options supplémentaires
     * @return le prix total
     */
    @GetMapping("/voyage/{id}/price")
    @ResponseBody
    public String calculateVoyagePrice(@PathVariable Long id, 
                                     @RequestParam int participants,
                                     @RequestParam(required = false) List<String> options) {
        try {
            return voyageService.calculateTotalPrice(id, participants, options).toString();
        } catch (Exception e) {
            return "0";
        }
    }

    /**
     * Affiche la galerie d'images d'un voyage.
     * 
     * @param id l'ID du voyage
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/voyage/{id}/gallery")
    public String voyageGallery(@PathVariable Long id, Model model) {
        Voyage voyage = voyageService.findVoyageById(id)
                .orElseThrow(() -> new RuntimeException("Voyage non trouvé: " + id));

        model.addAttribute("voyage", voyage);
        return "details/gallery";
    }

    /**
     * Affiche les avis pour un voyage.
     * 
     * @param id l'ID du voyage
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/voyage/{id}/reviews")
    public String voyageReviews(@PathVariable Long id, Model model) {
        Voyage voyage = voyageService.findVoyageById(id)
                .orElseThrow(() -> new RuntimeException("Voyage non trouvé: " + id));

        model.addAttribute("voyage", voyage);
        // TODO: Ajouter la logique pour récupérer les avis
        return "details/reviews";
    }

    /**
     * Affiche l'itinéraire d'un voyage.
     * 
     * @param id l'ID du voyage
     * @param model le modèle Spring MVC
     * @return le nom de la vue JSP
     */
    @GetMapping("/voyage/{id}/itinerary")
    public String voyageItinerary(@PathVariable Long id, Model model) {
        Voyage voyage = voyageService.findVoyageById(id)
                .orElseThrow(() -> new RuntimeException("Voyage non trouvé: " + id));

        model.addAttribute("voyage", voyage);
        return "details/itinerary";
    }
}
