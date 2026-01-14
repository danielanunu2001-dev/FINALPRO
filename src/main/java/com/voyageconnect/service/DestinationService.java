package com.voyageconnect.service;

import com.voyageconnect.entity.Destination;

import java.util.List;
import java.util.Optional;

/**
 * Interface de service pour la gestion des destinations.
 * 
 * Fournit les opérations métier pour la création, recherche,
 * modification et gestion des destinations de voyage.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
public interface DestinationService {

    /**
     * Crée une nouvelle destination.
     * 
     * @param destination la destination à créer
     * @return la destination créée
     * @throws DuplicateResourceException si la destination existe déjà
     */
    Destination createDestination(Destination destination);

    /**
     * Met à jour une destination existante.
     * 
     * @param id l'ID de la destination
     * @param destinationDetails les nouvelles informations
     * @return la destination mise à jour
     * @throws ResourceNotFoundException si la destination n'existe pas
     * @throws OptimisticLockingException en cas de conflit de modification
     */
    Destination updateDestination(Long id, Destination destinationDetails);

    /**
     * Recherche une destination par son ID.
     * 
     * @param id l'ID de la destination
     * @return la destination trouvée ou Optional.empty()
     */
    Optional<Destination> findDestinationById(Long id);

    /**
     * Recherche une destination par sa ville.
     * 
     * @param city la ville
     * @return la destination trouvée ou Optional.empty()
     */
    Optional<Destination> findDestinationByCity(String city);

    /**
     * Recherche des destinations par pays.
     * 
     * @param country le pays
     * @return la liste des destinations du pays
     */
    List<Destination> findDestinationsByCountry(String country);

    /**
     * Retourne toutes les destinations.
     * 
     * @return la liste de toutes les destinations
     */
    List<Destination> findAllDestinations();

    /**
     * Supprime une destination.
     * 
     * @param id l'ID de la destination à supprimer
     * @throws ResourceNotFoundException si la destination n'existe pas
     * @throws BusinessRuleException si des voyages existent
     */
    void deleteDestination(Long id);

    /**
     * Recherche des destinations par terme de recherche.
     * 
     * @param searchTerm le terme de recherche
     * @return la liste des destinations correspondantes
     */
    List<Destination> searchDestinations(String searchTerm);

    /**
     * Recherche les destinations les plus populaires.
     * 
     * @return la liste des destinations populaires
     */
    List<Destination> findPopularDestinations();

    /**
     * Recherche des destinations avec des voyages actifs.
     * 
     * @return la liste des destinations ayant des voyages actifs
     */
    List<Destination> findDestinationsWithActiveVoyages();

    /**
     * Compte le nombre de destinations par pays.
     * 
     * @param country le pays
     * @return le nombre de destinations dans ce pays
     */
    long countDestinationsByCountry(String country);

    /**
     * Recherche toutes les destinations triées par ville puis pays.
     * 
     * @return la liste des destinations triées
     */
    List<Destination> findAllSorted();
}
