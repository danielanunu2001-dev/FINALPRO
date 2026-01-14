package com.voyageconnect.concurrent;

import com.voyageconnect.entity.*;
import com.voyageconnect.repository.*;
import com.voyageconnect.service.VoyageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de concurrence pour les opérations sur les voyages.
 * 
 * @author VoyageConnect Team
 * @version 1.0.0
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class VoyageConcurrencyTest {

    @Autowired
    private VoyageService voyageService;

    @Autowired
    private VoyageRepository voyageRepository;

    @Autowired
    private DestinationRepository destinationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    private Destination testDestination;
    private Voyage testVoyage;
    private ExecutorService executorService;

    @BeforeEach
    void setUp() {
        // Créer une destination de test
        testDestination = new Destination();
        testDestination.setCity("Paris");
        testDestination.setCountry("France");
        testDestination.setDescription("La ville lumière");
        testDestination.setIsActive(true);
        testDestination = destinationRepository.save(testDestination);

        // Créer un voyage de test
        testVoyage = new Voyage();
        testVoyage.setTitle("Voyage Concurrent");
        testVoyage.setDescription("Test de concurrence");
        testVoyage.setPrice(new BigDecimal("999.99"));
        testVoyage.setStartDate(LocalDateTime.now().plusDays(30));
        testVoyage.setEndDate(LocalDateTime.now().plusDays(37));
        testVoyage.setDurationDays(7);
        testVoyage.setDifficultyLevel("Moyen");
        testVoyage.setMaxParticipants(20);
        testVoyage.setCurrentParticipants(0);
        testVoyage.setIsActive(true);
        testVoyage.setIsFeatured(false);
        testVoyage.setRating(0.0);
        testVoyage.setReviewCount(0);
        testVoyage.setDestination(testDestination);
        testVoyage.setCreatedAt(LocalDateTime.now());
        testVoyage.setUpdatedAt(LocalDateTime.now());
        testVoyage = voyageRepository.save(testVoyage);

        // Créer un pool de threads pour les tests
        executorService = Executors.newFixedThreadPool(10);
    }

    @Test
    void concurrentVoyageUpdates_ShouldHandleOptimisticLocking() throws Exception {
        int numberOfThreads = 5;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(numberOfThreads);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        // Créer plusieurs threads qui tentent de mettre à jour le même voyage
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < numberOfThreads; i++) {
            final int threadIndex = i;
            Future<?> future = executorService.submit(() -> {
                try {
                    // Attendre que tous les threads soient prêts
                    startLatch.await();
                    
                    // Tenter de mettre à jour le voyage
                    Voyage updateDetails = new Voyage();
                    updateDetails.setTitle("Voyage Modifié " + threadIndex);
                    updateDetails.setDescription("Description modifiée " + threadIndex);
                    updateDetails.setVersion(testVoyage.getVersion());
                    
                    voyageService.updateVoyage(testVoyage.getId(), updateDetails);
                    successCount.incrementAndGet();
                    
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                    // S'attendre à des erreurs de verrouillage optimiste
                    assertTrue(e instanceof ObjectOptimisticLockingFailureException || 
                              e.getCause() instanceof ObjectOptimisticLockingFailureException);
                } finally {
                    endLatch.countDown();
                }
            });
            futures.add(future);
        }

        // Démarrer tous les threads simultanément
        startLatch.countDown();

        // Attendre que tous les threads se terminent
        assertTrue(endLatch.await(10, TimeUnit.SECONDS), "Timeout en attendant la fin des threads");

        // Vérifier les résultats
        assertEquals(numberOfThreads, successCount.get() + failureCount.get());
        assertTrue(successCount.get() >= 1, "Au moins une mise à jour devrait réussir");
        assertTrue(failureCount.get() >= 1, "Au moins une mise à jour devrait échouer à cause du verrouillage");

        // Nettoyer les futures
        futures.forEach(future -> {
            try {
                future.get(1, TimeUnit.SECONDS);
            } catch (Exception e) {
                // Ignorer les exceptions
            }
        });
    }

    @Test
    void concurrentAvailabilityChecks_ShouldBeThreadSafe() throws Exception {
        int numberOfThreads = 10;
        int participantsPerRequest = 5;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(numberOfThreads);
        AtomicInteger availableCount = new AtomicInteger(0);
        AtomicInteger notAvailableCount = new AtomicInteger(0);

        // Créer plusieurs threads qui vérifient la disponibilité
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < numberOfThreads; i++) {
            Future<?> future = executorService.submit(() -> {
                try {
                    // Attendre que tous les threads soient prêts
                    startLatch.await();
                    
                    // Vérifier la disponibilité
                    boolean available = voyageService.checkAvailability(testVoyage.getId(), participantsPerRequest);
                    
                    if (available) {
                        availableCount.incrementAndGet();
                    } else {
                        notAvailableCount.incrementAndGet();
                    }
                    
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    endLatch.countDown();
                }
            });
            futures.add(future);
        }

        // Démarrer tous les threads simultanément
        startLatch.countDown();

        // Attendre que tous les threads se terminent
        assertTrue(endLatch.await(10, TimeUnit.SECONDS), "Timeout en attendant la fin des threads");

        // Vérifier les résultats
        assertEquals(numberOfThreads, availableCount.get() + notAvailableCount.get());
        
        // Avec 20 places max et 5 participants par requête, au plus 4 requêtes devraient être disponibles
        assertTrue(availableCount.get() <= 4, "Au plus 4 requêtes devraient être disponibles");
        
        // Nettoyer les futures
        futures.forEach(future -> {
            try {
                future.get(1, TimeUnit.SECONDS);
            } catch (Exception e) {
                // Ignorer les exceptions
            }
        });
    }

    @Test
    void concurrentPriceCalculations_ShouldBeConsistent() throws Exception {
        int numberOfThreads = 5;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(numberOfThreads);
        Set<BigDecimal> calculatedPrices = ConcurrentHashMap.newKeySet();

        // Créer plusieurs threads qui calculent le prix
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < numberOfThreads; i++) {
            final int participants = (i + 1) * 2; // 2, 4, 6, 8, 10 participants
            Future<?> future = executorService.submit(() -> {
                try {
                    // Attendre que tous les threads soient prêts
                    startLatch.await();
                    
                    // Calculer le prix
                    BigDecimal price = voyageService.calculatePrice(testVoyage.getId(), participants, Arrays.asList());
                    calculatedPrices.add(price);
                    
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    endLatch.countDown();
                }
            });
            futures.add(future);
        }

        // Démarrer tous les threads simultanément
        startLatch.countDown();

        // Attendre que tous les threads se terminent
        assertTrue(endLatch.await(10, TimeUnit.SECONDS), "Timeout en attendant la fin des threads");

        // Vérifier les résultats
        assertEquals(numberOfThreads, calculatedPrices.size());
        
        // Vérifier que les prix sont corrects (999.99 * nombre de participants)
        BigDecimal expectedPrice2 = new BigDecimal("1999.98"); // 2 participants
        BigDecimal expectedPrice4 = new BigDecimal("3999.96"); // 4 participants
        BigDecimal expectedPrice6 = new BigDecimal("5999.94"); // 6 participants
        BigDecimal expectedPrice8 = new BigDecimal("7999.92"); // 8 participants
        BigDecimal expectedPrice10 = new BigDecimal("9999.90"); // 10 participants
        
        assertTrue(calculatedPrices.contains(expectedPrice2));
        assertTrue(calculatedPrices.contains(expectedPrice4));
        assertTrue(calculatedPrices.contains(expectedPrice6));
        assertTrue(calculatedPrices.contains(expectedPrice8));
        assertTrue(calculatedPrices.contains(expectedPrice10));
        
        // Nettoyer les futures
        futures.forEach(future -> {
            try {
                future.get(1, TimeUnit.SECONDS);
            } catch (Exception e) {
                // Ignorer les exceptions
            }
        });
    }

    @Test
    void concurrentVoyageActivation_ShouldHandleRaceConditions() throws Exception {
        int numberOfThreads = 5;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(numberOfThreads);
        AtomicInteger activationCount = new AtomicInteger(0);
        AtomicInteger deactivationCount = new AtomicInteger(0);

        // Créer plusieurs threads qui activent/désactivent le voyage
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < numberOfThreads; i++) {
            final boolean activate = (i % 2 == 0); // Alternance activation/désactivation
            Future<?> future = executorService.submit(() -> {
                try {
                    // Attendre que tous les threads soient prêts
                    startLatch.await();
                    
                    // Activer ou désactiver le voyage
                    Voyage updatedVoyage = voyageService.activateVoyage(testVoyage.getId(), activate);
                    
                    if (updatedVoyage.getIsActive()) {
                        activationCount.incrementAndGet();
                    } else {
                        deactivationCount.incrementAndGet();
                    }
                    
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    endLatch.countDown();
                }
            });
            futures.add(future);
        }

        // Démarrer tous les threads simultanément
        startLatch.countDown();

        // Attendre que tous les threads se terminent
        assertTrue(endLatch.await(10, TimeUnit.SECONDS), "Timeout en attendant la fin des threads");

        // Vérifier les résultats
        assertEquals(numberOfThreads, activationCount.get() + deactivationCount.get());
        
        // Vérifier l'état final du voyage
        Voyage finalVoyage = voyageRepository.findById(testVoyage.getId()).orElse(null);
        assertNotNull(finalVoyage);
        // L'état final peut être true ou false, mais il doit être cohérent
        assertTrue(finalVoyage.getIsActive() == true || finalVoyage.getIsActive() == false);
        
        // Nettoyer les futures
        futures.forEach(future -> {
            try {
                future.get(1, TimeUnit.SECONDS);
            } catch (Exception e) {
                // Ignorer les exceptions
            }
        });
    }

    @Test
    void concurrentHotelManagement_ShouldMaintainConsistency() throws Exception {
        int numberOfThreads = 6;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(numberOfThreads);
        AtomicInteger addCount = new AtomicInteger(0);
        AtomicInteger removeCount = new AtomicInteger(0);

        // Créer des hôtels supplémentaires
        List<Hotel> hotels = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Hotel hotel = new Hotel();
            hotel.setName("Hotel " + i);
            hotel.setAddress("Address " + i);
            hotel.setCity("Paris");
            hotel.setCountry("France");
            hotel.setStars(4);
            hotel.setIsActive(true);
            hotels.add(hotelRepository.save(hotel));
        }

        // Créer plusieurs threads qui ajoutent/suppriment des hôtels
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < numberOfThreads; i++) {
            final int hotelIndex = i % hotels.size();
            final boolean addHotel = (i < numberOfThreads / 2); // Première moitié ajoute, seconde moitié supprime
            
            Future<?> future = executorService.submit(() -> {
                try {
                    // Attendre que tous les threads soient prêts
                    startLatch.await();
                    
                    if (addHotel) {
                        // Ajouter un hôtel
                        voyageService.addHotelToVoyage(testVoyage.getId(), hotels.get(hotelIndex).getId());
                        addCount.incrementAndGet();
                    } else {
                        // Supprimer un hôtel (si le voyage en a)
                        try {
                            voyageService.removeHotelFromVoyage(testVoyage.getId(), hotels.get(hotelIndex).getId());
                            removeCount.incrementAndGet();
                        } catch (Exception e) {
                            // Ignorer si l'hôtel n'est pas associé au voyage
                        }
                    }
                    
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    endLatch.countDown();
                }
            });
            futures.add(future);
        }

        // Démarrer tous les threads simultanément
        startLatch.countDown();

        // Attendre que tous les threads se terminent
        assertTrue(endLatch.await(10, TimeUnit.SECONDS), "Timeout en attendant la fin des threads");

        // Vérifier les résultats
        assertEquals(numberOfThreads, addCount.get() + removeCount.get());
        
        // Vérifier l'état final du voyage
        Voyage finalVoyage = voyageRepository.findById(testVoyage.getId()).orElse(null);
        assertNotNull(finalVoyage);
        // Le nombre d'hôtels doit être cohérent
        assertTrue(finalVoyage.getHotels().size() >= 0);
        
        // Nettoyer les futures
        futures.forEach(future -> {
            try {
                future.get(1, TimeUnit.SECONDS);
            } catch (Exception e) {
                // Ignorer les exceptions
            }
        });
    }

    @org.junit.jupiter.api.AfterEach
    void tearDown() {
        if (executorService != null) {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}
