-- Données de test pour VoyageConnect

-- Insérer les rôles
INSERT INTO role (id, name, description, is_active, created_at, updated_at) VALUES 
(1, 'ADMIN', 'Administrateur système', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'CLIENT', 'Client', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'AGENT', 'Agent de voyage', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insérer les destinations
INSERT INTO destination (id, city, country, description, is_active, created_at, updated_at) VALUES 
(1, 'Paris', 'France', 'La ville lumière', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Rome', 'Italie', 'La ville éternelle', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Londres', 'Royaume-Uni', 'La capitale britannique', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'New York', 'États-Unis', 'La ville qui ne dort jamais', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'Tokyo', 'Japon', 'La capitale japonaise', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insérer les hôtels
INSERT INTO hotel (id, name, address, city, country, stars, is_active, created_at, updated_at) VALUES 
(1, 'Hôtel de Paris', '123 Rue de la Paix', 'Paris', 'France', 5, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Grand Hôtel Rome', '456 Via Roma', 'Rome', 'Italie', 4, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'London Plaza', '789 Oxford Street', 'Londres', 'Royaume-Uni', 4, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'NYC Grand Hotel', '321 Broadway', 'New York', 'États-Unis', 5, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'Tokyo Tower Hotel', '654 Shibuya', 'Tokyo', 'Japon', 4, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insérer les vols
INSERT INTO flight (id, flight_number, airline, departure_city, arrival_city, departure_time, arrival_time, is_active, created_at, updated_at) VALUES 
(1, 'AF123', 'Air France', 'New York', 'Paris', '2024-06-01 10:00:00', '2024-06-01 23:00:00', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'AZ456', 'Alitalia', 'Paris', 'Rome', '2024-06-02 08:00:00', '2024-06-02 10:30:00', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'BA789', 'British Airways', 'Rome', 'Londres', '2024-06-03 12:00:00', '2024-06-03 14:00:00', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'UA012', 'United Airlines', 'Londres', 'New York', '2024-06-04 15:00:00', '2024-06-04 18:00:00', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'JL345', 'Japan Airlines', 'New York', 'Tokyo', '2024-06-05 20:00:00', '2024-06-06 22:00:00', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insérer les utilisateurs de test
INSERT INTO user (id, username, email, password, first_name, last_name, phone_number, is_active, email_verified, created_at, updated_at, version) VALUES 
(1, 'admin', 'admin@voyageconnect.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6ukx.LrDu', 'Admin', 'User', '+33612345678', true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1),
(2, 'testuser', 'test@voyageconnect.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6ukx.LrDu', 'Test', 'User', '+33687654321', true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1),
(3, 'client1', 'client1@voyageconnect.com', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj6ukx.LrDu', 'Client', 'One', '+33611111111', true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1);

-- Associer les rôles aux utilisateurs
INSERT INTO user_role (user_id, role_id) VALUES 
(1, 1), -- admin -> ADMIN
(1, 2), -- admin -> CLIENT
(2, 2), -- testuser -> CLIENT
(3, 2); -- client1 -> CLIENT

-- Insérer les voyages de test
INSERT INTO voyage (id, title, description, price, original_price, discount_percentage, start_date, end_date, duration_days, difficulty_level, max_participants, current_participants, is_active, is_featured, rating, review_count, destination_id, created_at, updated_at, version) VALUES 
(1, 'Séjour à Paris', 'Découvrez la ville lumière avec ce voyage exceptionnel', 999.99, NULL, NULL, '2024-07-01 10:00:00', '2024-07-08 18:00:00', 7, 'Facile', 20, 0, true, true, 4.5, 10, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1),
(2, 'Aventure à Rome', 'Explorez la ville éternelle et ses trésors historiques', 1299.99, 1499.99, 13.33, '2024-07-15 10:00:00', '2024-07-22 18:00:00', 7, 'Moyen', 15, 5, true, true, 4.8, 15, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1),
(3, 'Weekend à Londres', 'Un week-end inoubliable dans la capitale britannique', 799.99, NULL, NULL, '2024-08-01 10:00:00', '2024-08-04 18:00:00', 3, 'Facile', 25, 10, true, false, 4.2, 8, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1),
(4, 'New York Experience', 'Vivez l'expérience américaine dans la Grosse Pomme', 1999.99, NULL, NULL, '2024-08-10 10:00:00', '2024-08-17 18:00:00', 7, 'Difficile', 10, 3, true, true, 4.9, 20, 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1),
(5, 'Découverte de Tokyo', 'Plongez dans la culture japonaise moderne et traditionnelle', 1799.99, 1999.99, 10.0, '2024-09-01 10:00:00', '2024-09-08 18:00:00', 7, 'Moyen', 12, 8, true, false, 4.7, 12, 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1);

-- Associer les hôtels aux voyages
INSERT INTO voyage_hotels (voyage_id, hotel_id) VALUES 
(1, 1), -- Paris -> Hôtel de Paris
(2, 2), -- Rome -> Grand Hôtel Rome
(3, 3), -- Londres -> London Plaza
(4, 4), -- New York -> NYC Grand Hotel
(5, 5); -- Tokyo -> Tokyo Tower Hotel

-- Associer les vols aux voyages
INSERT INTO voyage_flights (voyage_id, flight_id) VALUES 
(1, 1), -- Paris -> Vol AF123
(2, 2), -- Rome -> Vol AZ456
(3, 3), -- Londres -> Vol BA789
(4, 4), -- New York -> Vol UA012
(5, 5); -- Tokyo -> Vol JL345

-- Insérer quelques réservations de test
INSERT INTO reservation (id, reference, status, participants, total_price, special_requests, reservation_date, user_id, voyage_id, created_at, updated_at, version) VALUES 
(1, 'RES-2024-001', 'CONFIRMED', 2, 2599.98, 'Chambre avec vue', '2024-05-01 10:00:00', 2, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1),
(2, 'RES-2024-002', 'PENDING', 1, 799.99, 'Allergie végétarienne', '2024-05-15 14:30:00', 3, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1),
(3, 'RES-2024-003', 'CONFIRMED', 3, 5999.97, 'Guide francophone', '2024-05-20 09:15:00', 2, 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1);

-- Insérer quelques avis de test
INSERT INTO review (id, rating, comment, review_date, user_id, voyage_id, created_at, updated_at, version) VALUES 
(1, 5, 'Excellent voyage, très bien organisé !', '2024-04-15 10:00:00', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1),
(2, 4, 'Très bon séjour, mais un peu cher', '2024-04-20 14:30:00', 3, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1),
(3, 5, 'Rome est magnifique, guide très compétent', '2024-05-01 16:00:00', 2, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1),
(4, 4, 'Londres est super, hôtel un peu loin', '2024-05-05 11:00:00', 3, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1),
(5, 5, 'New York est incroyable !', '2024-05-10 13:45:00', 2, 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1);
