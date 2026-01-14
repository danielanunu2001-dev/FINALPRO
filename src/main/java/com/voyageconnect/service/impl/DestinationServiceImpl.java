package com.voyageconnect.service.impl;

import com.voyageconnect.entity.Destination;
import com.voyageconnect.exception.*;
import com.voyageconnect.repository.DestinationRepository;
import com.voyageconnect.repository.VoyageRepository;
import com.voyageconnect.service.DestinationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implémentation du service de gestion des destinations.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@Service
@Transactional
public class DestinationServiceImpl implements DestinationService {

    private final DestinationRepository destinationRepository;
    private final VoyageRepository voyageRepository;

    public DestinationServiceImpl(DestinationRepository destinationRepository, VoyageRepository voyageRepository) {
        this.destinationRepository = destinationRepository;
        this.voyageRepository = voyageRepository;
    }

    @Override
    public Destination createDestination(Destination destination) {
        // Vérifier si la destination existe déjà (même ville et pays)
        Optional<Destination> existing = destinationRepository.findByCityAndCountry(
                destination.getCity(), destination.getCountry());
        
        if (existing.isPresent()) {
            throw new DuplicateResourceException("Destination", "city,country", 
                    destination.getCity() + "," + destination.getCountry());
        }

        return destinationRepository.save(destination);
    }

    @Override
    public Destination updateDestination(Long id, Destination destinationDetails) {
        Destination destination = findDestinationById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destination", id));

        // Mettre à jour les champs
        if (destinationDetails.getCity() != null) {
            destination.setCity(destinationDetails.getCity());
        }

        if (destinationDetails.getCountry() != null) {
            destination.setCountry(destinationDetails.getCountry());
        }

        if (destinationDetails.getDescription() != null) {
            destination.setDescription(destinationDetails.getDescription());
        }

        if (destinationDetails.getImageUrl() != null) {
            destination.setImageUrl(destinationDetails.getImageUrl());
        }

        if (destinationDetails.getLatitude() != null) {
            destination.setLatitude(destinationDetails.getLatitude());
        }

        if (destinationDetails.getLongitude() != null) {
            destination.setLongitude(destinationDetails.getLongitude());
        }

        if (destinationDetails.getTimezone() != null) {
            destination.setTimezone(destinationDetails.getTimezone());
        }

        if (destinationDetails.getCurrency() != null) {
            destination.setCurrency(destinationDetails.getCurrency());
        }

        if (destinationDetails.getLanguage() != null) {
            destination.setLanguage(destinationDetails.getLanguage());
        }

        return destinationRepository.save(destination);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Destination> findDestinationById(Long id) {
        return destinationRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Destination> findDestinationByCity(String city) {
        return destinationRepository.findByCity(city);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Destination> findDestinationsByCountry(String country) {
        return destinationRepository.findByCountry(country);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Destination> findAllDestinations() {
        return destinationRepository.findAll();
    }

    @Override
    public void deleteDestination(Long id) {
        Destination destination = findDestinationById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destination", id));

        // Vérifier s'il y a des voyages associés
        long voyageCount = voyageRepository.countByDestinationId(id);
        if (voyageCount > 0) {
            throw new BusinessRuleException("Impossible de supprimer une destination avec des voyages existants");
        }

        destinationRepository.delete(destination);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Destination> searchDestinations(String searchTerm) {
        return destinationRepository.findBySearchTerm(searchTerm);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Destination> findPopularDestinations() {
        return destinationRepository.findPopularDestinations();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Destination> findDestinationsWithActiveVoyages() {
        return destinationRepository.findDestinationsWithActiveVoyages();
    }

    @Override
    @Transactional(readOnly = true)
    public long countDestinationsByCountry(String country) {
        return destinationRepository.countByCountry(country);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Destination> findAllSorted() {
        return destinationRepository.findAllOrderByCityCountry();
    }
}
