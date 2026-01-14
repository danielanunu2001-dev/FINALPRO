package com.voyageconnect.service.impl;

import com.voyageconnect.entity.Reservation;
import com.voyageconnect.entity.User;
import com.voyageconnect.entity.Voyage;
import com.voyageconnect.entity.Hotel;
import com.voyageconnect.entity.Flight;
import com.voyageconnect.exception.*;
import com.voyageconnect.repository.ReservationRepository;
import com.voyageconnect.repository.UserRepository;
import com.voyageconnect.repository.VoyageRepository;
import com.voyageconnect.repository.HotelRepository;
import com.voyageconnect.repository.FlightRepository;
import com.voyageconnect.service.BookingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implémentation du service de gestion des réservations.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Service
@Transactional
public class BookingServiceImpl implements BookingService {

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final VoyageRepository voyageRepository;
    private final HotelRepository hotelRepository;
    private final FlightRepository flightRepository;

    public BookingServiceImpl(ReservationRepository reservationRepository,
                            UserRepository userRepository,
                            VoyageRepository voyageRepository,
                            HotelRepository hotelRepository,
                            FlightRepository flightRepository) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.voyageRepository = voyageRepository;
        this.hotelRepository = hotelRepository;
        this.flightRepository = flightRepository;
    }

    @Override
    public Reservation createReservation(Reservation reservation) {
        // Valider l'utilisateur
        if (reservation.getUser() == null || reservation.getUser().getId() == null) {
            throw new BusinessRuleException("L'utilisateur est obligatoire pour une réservation");
        }
        
        User user = userRepository.findById(reservation.getUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", reservation.getUser().getId()));
        reservation.setUser(user);

        // Valider le service (voyage, hôtel ou vol)
        validateReservationService(reservation);

        // Calculer le prix total si non spécifié
        if (reservation.getTotalPrice() == null) {
            reservation.setTotalPrice(calculateReservationPrice(reservation));
        }

        // Valider le nombre de participants
        if (reservation.getNumberOfParticipants() == null || reservation.getNumberOfParticipants() <= 0) {
            throw new BusinessRuleException("Le nombre de participants doit être positif");
        }

        // Vérifier la disponibilité
        checkServiceAvailability(reservation);

        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation createVoyageReservation(Long userId, Long voyageId, int numberOfParticipants, String specialRequests) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Voyage voyage = voyageRepository.findById(voyageId)
                .orElseThrow(() -> new ResourceNotFoundException("Voyage", voyageId));

        // Vérifier la disponibilité
        if (!voyageRepository.findById(voyageId).map(v -> v.getIsActive()).orElse(false)) {
            throw new BusinessRuleException("Le voyage n'est pas actif");
        }

        Integer availablePlaces = voyage.getAvailablePlaces();
        if (availablePlaces != null && availablePlaces < numberOfParticipants) {
            throw new InsufficientAvailabilityException("places", numberOfParticipants, availablePlaces);
        }

        // Créer la réservation
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setVoyage(voyage);
        reservation.setNumberOfParticipants(numberOfParticipants);
        reservation.setSpecialRequests(specialRequests);
        reservation.setTotalPrice(voyage.getPrice().multiply(BigDecimal.valueOf(numberOfParticipants)));

        // Sauvegarder la réservation
        reservation = reservationRepository.save(reservation);

        // Mettre à jour les places disponibles
        if (availablePlaces != null) {
            voyage.setAvailablePlaces(availablePlaces - numberOfParticipants);
            voyageRepository.save(voyage);
        }

        return reservation;
    }

    @Override
    public Reservation createHotelReservation(Long userId, Long hotelId, int numberOfRooms, 
                                            LocalDateTime checkInDate, LocalDateTime checkOutDate, 
                                            String specialRequests) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", hotelId));

        // Valider les dates
        if (checkInDate != null && checkOutDate != null && checkInDate.isAfter(checkOutDate)) {
            throw new BusinessRuleException("La date d'arrivée doit être antérieure à la date de départ");
        }

        // Vérifier la disponibilité
        Integer availableRooms = hotel.getAvailableRooms();
        if (availableRooms != null && availableRooms < numberOfRooms) {
            throw new InsufficientAvailabilityException("chambres", numberOfRooms, availableRooms);
        }

        // Calculer le nombre de nuits
        long nights = 1;
        if (checkInDate != null && checkOutDate != null) {
            nights = java.time.Duration.between(checkInDate, checkOutDate).toDays();
            if (nights <= 0) nights = 1;
        }

        // Créer la réservation
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setHotel(hotel);
        reservation.setNumberOfParticipants(numberOfRooms);
        reservation.setSpecialRequests(specialRequests);
        reservation.setTotalPrice(hotel.getPricePerNight().multiply(BigDecimal.valueOf(numberOfRooms * nights)));

        // Sauvegarder la réservation
        reservation = reservationRepository.save(reservation);

        // Mettre à jour les chambres disponibles
        if (availableRooms != null) {
            hotel.setAvailableRooms(availableRooms - numberOfRooms);
            hotelRepository.save(hotel);
        }

        return reservation;
    }

    @Override
    public Reservation createFlightReservation(Long userId, Long flightId, int numberOfSeats, String specialRequests) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", flightId));

        // Vérifier la disponibilité
        Integer availableSeats = flight.getAvailableSeats();
        if (availableSeats != null && availableSeats < numberOfSeats) {
            throw new InsufficientAvailabilityException("sièges", numberOfSeats, availableSeats);
        }

        // Créer la réservation
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setFlight(flight);
        reservation.setNumberOfParticipants(numberOfSeats);
        reservation.setSpecialRequests(specialRequests);
        reservation.setTotalPrice(flight.getPrice().multiply(BigDecimal.valueOf(numberOfSeats)));

        // Sauvegarder la réservation
        reservation = reservationRepository.save(reservation);

        // Mettre à jour les sièges disponibles
        if (availableSeats != null) {
            flight.setAvailableSeats(availableSeats - numberOfSeats);
            flightRepository.save(flight);
        }

        return reservation;
    }

    @Override
    public Reservation updateReservation(Long id, Reservation reservationDetails) {
        Reservation reservation = findReservationById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        // Vérifier que la réservation peut être modifiée
        if (!isReservationModifiable(id)) {
            throw new BusinessRuleException("Cette réservation ne peut pas être modifiée");
        }

        // Mettre à jour les champs modifiables
        if (reservationDetails.getSpecialRequests() != null) {
            reservation.setSpecialRequests(reservationDetails.getSpecialRequests());
        }

        if (reservationDetails.getContactPhone() != null) {
            reservation.setContactPhone(reservationDetails.getContactPhone());
        }

        if (reservationDetails.getContactEmail() != null) {
            reservation.setContactEmail(reservationDetails.getContactEmail());
        }

        if (reservationDetails.getNotes() != null) {
            reservation.setNotes(reservationDetails.getNotes());
        }

        return reservationRepository.save(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Reservation> findReservationById(Long id) {
        return reservationRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Reservation> findReservationByNumber(String reservationNumber) {
        return reservationRepository.findByReservationNumber(reservationNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> findReservationsByUser(Long userId) {
        return reservationRepository.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> findAllReservations() {
        return reservationRepository.findAll();
    }

    @Override
    public Reservation confirmReservation(Long id) {
        Reservation reservation = findReservationById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        if (reservation.getStatus() != Reservation.ReservationStatus.PENDING) {
            throw new BusinessRuleException("Seules les réservations en attente peuvent être confirmées");
        }

        reservation.confirm();
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation cancelReservation(Long id, String reason) {
        Reservation reservation = findReservationById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        if (!isReservationCancellable(id)) {
            throw new BusinessRuleException("Cette réservation ne peut pas être annulée");
        }

        // Restituer les places/ressources
        restoreResources(reservation);

        reservation.cancel(reason);
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation updatePaymentStatus(Long id, String paymentStatus, String paymentId, String paymentMethod) {
        Reservation reservation = findReservationById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        reservation.setPaymentStatus(paymentStatus);
        if (paymentId != null) {
            reservation.setPaymentId(paymentId);
        }
        if (paymentMethod != null) {
            reservation.setPaymentMethod(paymentMethod);
        }

        // Si le paiement est confirmé et la réservation est en attente, la confirmer automatiquement
        if ("PAID".equals(paymentStatus) && reservation.getStatus() == Reservation.ReservationStatus.PENDING) {
            reservation.confirm();
        }

        return reservationRepository.save(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> findReservationsByStatus(Reservation.ReservationStatus status) {
        return reservationRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> findReservationsByPaymentStatus(String paymentStatus) {
        return reservationRepository.findByPaymentStatus(paymentStatus);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> findUpcomingReservations(Long userId) {
        return reservationRepository.findUpcomingConfirmedReservations(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> findRecentReservations(int limit) {
        return reservationRepository.findRecentReservationsByUser(null).stream()
                .limit(limit)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> searchReservations(String searchTerm, Long userId) {
        if (userId != null) {
            return reservationRepository.findBySearchTermAndUser(searchTerm, userId);
        }
        // TODO: Implémenter la recherche globale pour les administrateurs
        return List.of();
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateReservationPrice(Reservation reservation) {
        BigDecimal price = BigDecimal.ZERO;

        if (reservation.getVoyage() != null) {
            price = reservation.getVoyage().getPrice().multiply(BigDecimal.valueOf(reservation.getNumberOfParticipants()));
        } else if (reservation.getHotel() != null) {
            // TODO: Calculer en fonction du nombre de nuits
            price = reservation.getHotel().getPricePerNight().multiply(BigDecimal.valueOf(reservation.getNumberOfParticipants()));
        } else if (reservation.getFlight() != null) {
            price = reservation.getFlight().getPrice().multiply(BigDecimal.valueOf(reservation.getNumberOfParticipants()));
        }

        return price;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isReservationModifiable(Long reservationId) {
        Optional<Reservation> reservationOpt = reservationRepository.findById(reservationId);
        if (reservationOpt.isEmpty()) {
            throw new ResourceNotFoundException("Reservation", reservationId);
        }

        Reservation reservation = reservationOpt.get();
        
        // Une réservation peut être modifiée si elle est en attente ou confirmée
        // et que la date de début du service n'est pas trop proche
        return reservation.getStatus() == Reservation.ReservationStatus.PENDING ||
               reservation.getStatus() == Reservation.ReservationStatus.CONFIRMED;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isReservationCancellable(Long reservationId) {
        Optional<Reservation> reservationOpt = reservationRepository.findById(reservationId);
        if (reservationOpt.isEmpty()) {
            throw new ResourceNotFoundException("Reservation", reservationId);
        }

        Reservation reservation = reservationOpt.get();
        
        // Une réservation peut être annulée si elle n'est pas déjà annulée ou complétée
        return reservation.getStatus() != Reservation.ReservationStatus.CANCELLED &&
               reservation.getStatus() != Reservation.ReservationStatus.COMPLETED;
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateCancellationFees(Long reservationId) {
        Optional<Reservation> reservationOpt = reservationRepository.findById(reservationId);
        if (reservationOpt.isEmpty()) {
            throw new ResourceNotFoundException("Reservation", reservationId);
        }

        Reservation reservation = reservationOpt.get();
        
        // TODO: Implémenter la logique de calcul des frais d'annulation
        // basée sur la date de début et les conditions d'annulation
        return reservation.getTotalPrice().multiply(BigDecimal.valueOf(0.1)); // 10% par défaut
    }

    @Override
    @Transactional(readOnly = true)
    public long countReservationsByUser(Long userId) {
        return reservationRepository.countByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateRevenue(LocalDateTime startDate, LocalDateTime endDate) {
        return reservationRepository.sumTotalPriceByPaymentStatus("PAID");
    }

    // Méthodes privées utilitaires

    private void validateReservationService(Reservation reservation) {
        int serviceCount = 0;
        
        if (reservation.getVoyage() != null) {
            serviceCount++;
            Voyage voyage = voyageRepository.findById(reservation.getVoyage().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Voyage", reservation.getVoyage().getId()));
            reservation.setVoyage(voyage);
        }
        
        if (reservation.getHotel() != null) {
            serviceCount++;
            Hotel hotel = hotelRepository.findById(reservation.getHotel().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Hotel", reservation.getHotel().getId()));
            reservation.setHotel(hotel);
        }
        
        if (reservation.getFlight() != null) {
            serviceCount++;
            Flight flight = flightRepository.findById(reservation.getFlight().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Flight", reservation.getFlight().getId()));
            reservation.setFlight(flight);
        }

        if (serviceCount != 1) {
            throw new BusinessRuleException("Une réservation doit concerner exactement un service (voyage, hôtel ou vol)");
        }
    }

    private void checkServiceAvailability(Reservation reservation) {
        if (reservation.getVoyage() != null) {
            Voyage voyage = reservation.getVoyage();
            if (!voyage.getIsActive()) {
                throw new BusinessRuleException("Le voyage n'est pas actif");
            }
            
            Integer availablePlaces = voyage.getAvailablePlaces();
            if (availablePlaces != null && availablePlaces < reservation.getNumberOfParticipants()) {
                throw new InsufficientAvailabilityException("places", reservation.getNumberOfParticipants(), availablePlaces);
            }
        }
        
        if (reservation.getHotel() != null) {
            Hotel hotel = reservation.getHotel();
            Integer availableRooms = hotel.getAvailableRooms();
            if (availableRooms != null && availableRooms < reservation.getNumberOfParticipants()) {
                throw new InsufficientAvailabilityException("chambres", reservation.getNumberOfParticipants(), availableRooms);
            }
        }
        
        if (reservation.getFlight() != null) {
            Flight flight = reservation.getFlight();
            Integer availableSeats = flight.getAvailableSeats();
            if (availableSeats != null && availableSeats < reservation.getNumberOfParticipants()) {
                throw new InsufficientAvailabilityException("sièges", reservation.getNumberOfParticipants(), availableSeats);
            }
        }
    }

    private void restoreResources(Reservation reservation) {
        if (reservation.getVoyage() != null) {
            Voyage voyage = reservation.getVoyage();
            if (voyage.getAvailablePlaces() != null) {
                voyage.setAvailablePlaces(voyage.getAvailablePlaces() + reservation.getNumberOfParticipants());
                voyageRepository.save(voyage);
            }
        }
        
        if (reservation.getHotel() != null) {
            Hotel hotel = reservation.getHotel();
            if (hotel.getAvailableRooms() != null) {
                hotel.setAvailableRooms(hotel.getAvailableRooms() + reservation.getNumberOfParticipants());
                hotelRepository.save(hotel);
            }
        }
        
        if (reservation.getFlight() != null) {
            Flight flight = reservation.getFlight();
            if (flight.getAvailableSeats() != null) {
                flight.setAvailableSeats(flight.getAvailableSeats() + reservation.getNumberOfParticipants());
                flightRepository.save(flight);
            }
        }
    }
}
