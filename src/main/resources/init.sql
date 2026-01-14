-- Script d'initialisation pour VoyageConnect
-- Compatible PostgreSQL avec données de test

-- Suppression des tables existantes (ordre inverse pour les contraintes)
DROP TABLE IF EXISTS stripe_events CASCADE;
DROP TABLE IF EXISTS reviews CASCADE;
DROP TABLE IF EXISTS reservations CASCADE;
DROP TABLE IF EXISTS voyage_flights CASCADE;
DROP TABLE IF EXISTS voyage_hotels CASCADE;
DROP TABLE IF EXISTS voyages CASCADE;
DROP TABLE IF EXISTS flights CASCADE;
DROP TABLE IF EXISTS hotels CASCADE;
DROP TABLE IF EXISTS user_roles CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS roles CASCADE;
DROP TABLE IF EXISTS destinations CASCADE;

-- Création des tables
CREATE TABLE destinations (
    id BIGSERIAL PRIMARY KEY,
    city VARCHAR(100) NOT NULL,
    country VARCHAR(100) NOT NULL,
    description TEXT,
    image_url VARCHAR(500),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    timezone VARCHAR(50),
    currency VARCHAR(3),
    language VARCHAR(10),
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(city, country)
);

CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    phone_number VARCHAR(20),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    account_non_expired BOOLEAN NOT NULL DEFAULT TRUE,
    account_non_locked BOOLEAN NOT NULL DEFAULT TRUE,
    credentials_non_expired BOOLEAN NOT NULL DEFAULT TRUE,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

CREATE TABLE hotels (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    address VARCHAR(500),
    description TEXT,
    image_url VARCHAR(500),
    stars INTEGER NOT NULL,
    price_per_night DECIMAL(10,2) NOT NULL,
    total_rooms INTEGER,
    available_rooms INTEGER,
    amenities VARCHAR(1000),
    check_in_time VARCHAR(5) DEFAULT '15:00',
    check_out_time VARCHAR(5) DEFAULT '11:00',
    rating DECIMAL(3,2),
    review_count INTEGER DEFAULT 0,
    version BIGINT DEFAULT 0,
    destination_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (destination_id) REFERENCES destinations(id)
);

CREATE TABLE flights (
    id BIGSERIAL PRIMARY KEY,
    flight_number VARCHAR(20) NOT NULL UNIQUE,
    airline VARCHAR(100) NOT NULL,
    departure_airport VARCHAR(100) NOT NULL,
    departure_airport_code VARCHAR(3),
    departure_time TIMESTAMP NOT NULL,
    arrival_airport VARCHAR(100) NOT NULL,
    arrival_airport_code VARCHAR(3),
    arrival_time TIMESTAMP NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    total_seats INTEGER,
    available_seats INTEGER,
    aircraft_type VARCHAR(50),
    description TEXT,
    image_url VARCHAR(500),
    version BIGINT DEFAULT 0,
    destination_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (destination_id) REFERENCES destinations(id)
);

CREATE TABLE voyages (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    image_url VARCHAR(500),
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    duration_days INTEGER NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    original_price DECIMAL(10,2),
    max_participants INTEGER,
    available_places INTEGER,
    difficulty_level VARCHAR(20),
    included_services VARCHAR(1000),
    excluded_services VARCHAR(1000),
    meeting_point VARCHAR(500),
    guide_included BOOLEAN DEFAULT FALSE,
    insurance_included BOOLEAN DEFAULT FALSE,
    transport_included BOOLEAN DEFAULT FALSE,
    meals_included BOOLEAN DEFAULT FALSE,
    rating DECIMAL(3,2),
    review_count INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    is_featured BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,
    destination_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (destination_id) REFERENCES destinations(id)
);

CREATE TABLE voyage_hotels (
    voyage_id BIGINT NOT NULL,
    hotel_id BIGINT NOT NULL,
    PRIMARY KEY (voyage_id, hotel_id),
    FOREIGN KEY (voyage_id) REFERENCES voyages(id) ON DELETE CASCADE,
    FOREIGN KEY (hotel_id) REFERENCES hotels(id) ON DELETE CASCADE
);

CREATE TABLE voyage_flights (
    voyage_id BIGINT NOT NULL,
    flight_id BIGINT NOT NULL,
    PRIMARY KEY (voyage_id, flight_id),
    FOREIGN KEY (voyage_id) REFERENCES voyages(id) ON DELETE CASCADE,
    FOREIGN KEY (flight_id) REFERENCES flights(id) ON DELETE CASCADE
);

CREATE TABLE reservations (
    id BIGSERIAL PRIMARY KEY,
    reservation_number VARCHAR(20) NOT NULL UNIQUE,
    number_of_participants INTEGER NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    special_requests VARCHAR(1000),
    contact_phone VARCHAR(20),
    contact_email VARCHAR(100),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    payment_status VARCHAR(20) DEFAULT 'PENDING',
    payment_method VARCHAR(50),
    payment_id VARCHAR(100),
    booking_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    confirmation_date TIMESTAMP,
    cancellation_date TIMESTAMP,
    cancellation_reason VARCHAR(500),
    notes VARCHAR(1000),
    version BIGINT DEFAULT 0,
    user_id BIGINT NOT NULL,
    voyage_id BIGINT,
    hotel_id BIGINT,
    flight_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (voyage_id) REFERENCES voyages(id),
    FOREIGN KEY (hotel_id) REFERENCES hotels(id),
    FOREIGN KEY (flight_id) REFERENCES flights(id)
);

CREATE TABLE reviews (
    id BIGSERIAL PRIMARY KEY,
    rating DECIMAL(3,2) NOT NULL,
    comment VARCHAR(2000),
    is_verified BOOLEAN DEFAULT FALSE,
    helpful_count INTEGER DEFAULT 0,
    version BIGINT DEFAULT 0,
    user_id BIGINT NOT NULL,
    voyage_id BIGINT,
    hotel_id BIGINT,
    flight_id BIGINT,
    reservation_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (voyage_id) REFERENCES voyages(id),
    FOREIGN KEY (hotel_id) REFERENCES hotels(id),
    FOREIGN KEY (flight_id) REFERENCES flights(id),
    FOREIGN KEY (reservation_id) REFERENCES reservations(id)
);

CREATE TABLE stripe_events (
    id BIGSERIAL PRIMARY KEY,
    stripe_event_id VARCHAR(255) NOT NULL UNIQUE,
    event_type VARCHAR(100) NOT NULL,
    processed BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Index pour optimiser les performances
CREATE INDEX idx_destinations_city ON destinations(city);
CREATE INDEX idx_destinations_country ON destinations(country);
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_voyages_start_date ON voyages(start_date);
CREATE INDEX idx_voyages_destination ON voyages(destination_id);
CREATE INDEX idx_voyages_active ON voyages(is_active);
CREATE INDEX idx_hotels_destination ON hotels(destination_id);
CREATE INDEX idx_flights_destination ON flights(destination_id);
CREATE INDEX idx_flights_departure_time ON flights(departure_time);
CREATE INDEX idx_reservations_user ON reservations(user_id);
CREATE INDEX idx_reservations_status ON reservations(status);
CREATE INDEX idx_reviews_user ON reviews(user_id);
CREATE INDEX idx_reviews_rating ON reviews(rating);

-- Trigger pour mettre à jour updated_at
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_destinations_updated_at BEFORE UPDATE ON destinations
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_hotels_updated_at BEFORE UPDATE ON hotels
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_flights_updated_at BEFORE UPDATE ON flights
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_voyages_updated_at BEFORE UPDATE ON voyages
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_reservations_updated_at BEFORE UPDATE ON reservations
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_reviews_updated_at BEFORE UPDATE ON reviews
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Insertion des données de test
INSERT INTO destinations (city, country, description, timezone, currency, language) VALUES
('Paris', 'France', 'La ville lumière avec la Tour Eiffel, le Louvre et l''art de vivre', 'Europe/Paris', 'EUR', 'fr'),
('Tokyo', 'Japon', 'Métropole moderne mêlant tradition et technologie', 'Asia/Tokyo', 'JPY', 'ja'),
('New York', 'États-Unis', 'La ville qui ne dort jamais avec Times Square et Central Park', 'America/New_York', 'USD', 'en');

INSERT INTO roles (name) VALUES
('ROLE_CLIENT'),
('ROLE_ADMIN');

-- Insertion des utilisateurs (mot de passe: "password" hashé avec BCrypt)
INSERT INTO users (username, email, password, first_name, last_name, enabled) VALUES
('client1', 'client1@voyageconnect.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Jean', 'Dupont', TRUE),
('admin', 'admin@voyageconnect.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Admin', 'System', TRUE);

INSERT INTO user_roles (user_id, role_id) VALUES
(1, 1), -- client1 -> ROLE_CLIENT
(2, 2); -- admin -> ROLE_ADMIN

-- Insertion des hôtels
INSERT INTO hotels (name, address, description, stars, price_per_night, total_rooms, available_rooms, amenities, destination_id) VALUES
('Hôtel de la Tour Eiffel', '15 Avenue de la Bourdonnais, Paris', 'Hôtel de luxe avec vue sur la Tour Eiffel', 5, 250.00, 100, 85, 'WiFi, Restaurant, Spa, Gym, Concierge', 1),
('Hilton Tokyo', '6-6-2 Nishi-Shinjuku, Shinjuku-ku, Tokyo', 'Hôtel moderne au cœur de Shinjuku', 4, 180.00, 200, 150, 'WiFi, Restaurant, Bar, Business Center', 2),
('Marriott Times Square', '1535 Broadway, New York', 'Hôtel emblématique à Times Square', 4, 220.00, 150, 120, 'WiFi, Restaurant, Fitness Center, Rooftop Bar', 3);

-- Insertion des vols
INSERT INTO flights (flight_number, airline, departure_airport, departure_airport_code, departure_time, arrival_airport, arrival_airport_code, arrival_time, price, total_seats, available_seats, destination_id) VALUES
('AF123', 'Air France', 'Paris CDG', 'CDG', '2024-06-15 10:30:00', 'Tokyo Narita', 'NRT', '2024-06-16 08:45:00', 850.00, 300, 250, 2),
('JL456', 'Japan Airlines', 'Tokyo Narita', 'NRT', '2024-06-20 14:15:00', 'New York JFK', 'JFK', '2024-06-20 12:30:00', 1200.00, 350, 280, 3),
('UA789', 'United Airlines', 'New York JFK', 'JFK', '2024-06-25 09:00:00', 'Paris CDG', 'CDG', '2024-06-25 22:15:00', 750.00, 280, 200, 1);

-- Insertion des voyages
INSERT INTO voyages (title, description, start_date, end_date, duration_days, price, original_price, max_participants, available_places, difficulty_level, included_services, excluded_services, guide_included, transport_included, meals_included, destination_id) VALUES
('Découverte de Paris', 'Explorez la ville lumière avec visites guidées et expériences gastronomiques', '2024-07-01 09:00:00', '2024-07-05 18:00:00', 5, 1200.00, 1500.00, 20, 15, 'Facile', 'Hôtel 4*, petit-déjeuner, visites guidées, transport local', 'Vols, déjeuners et dîners, assurances', TRUE, TRUE, TRUE, 1),
('Aventure Tokyo', 'Immersion totale dans la culture japonaise moderne et traditionnelle', '2024-08-10 08:00:00', '2024-08-17 20:00:00', 8, 2200.00, 2800.00, 15, 12, 'Moyen', 'Hôtel 3*, petit-déjeuner, guide francophone, transport JR Pass', 'Vols, la plupart des repas, assurances personnelles', TRUE, TRUE, FALSE, 2),
('City Break New York', 'Séjour intense dans la Big Apple avec Broadway et Central Park', '2024-09-05 10:00:00', '2024-09-08 16:00:00', 4, 1800.00, 2200.00, 25, 20, 'Facile', 'Hôtel 4*, petit-déjeuner, city tour, entrées musées', 'Vols, la plupart des repas, Broadway shows', FALSE, TRUE, FALSE, 3),
('Week-end romantique Paris', 'Échappée romantique pour deux dans la plus belle ville du monde', '2024-06-14 15:00:00', '2024-06-16 18:00:00', 3, 800.00, 1000.00, 10, 8, 'Facile', 'Hôtel 5*, petit-déjeuner, dîner romantique, croisière Seine', 'Vols, déjeuners, assurances', FALSE, TRUE, TRUE, 1);

-- Association voyages-hôtels
INSERT INTO voyage_hotels (voyage_id, hotel_id) VALUES
(1, 1), -- Découverte de Paris -> Hôtel de la Tour Eiffel
(2, 2), -- Aventure Tokyo -> Hilton Tokyo
(3, 3), -- City Break New York -> Marriott Times Square
(4, 1); -- Week-end romantique Paris -> Hôtel de la Tour Eiffel

-- Association voyages-vols
INSERT INTO voyage_flights (voyage_id, flight_id) VALUES
(2, 1), -- Aventure Tokyo -> Vol AF123
(3, 2), -- City Break New York -> Vol JL456
(4, 3); -- Week-end romantique Paris -> Vol UA789

-- Insertion de réservations de test
INSERT INTO reservations (reservation_number, number_of_participants, total_price, status, payment_status, user_id, voyage_id) VALUES
('RES1718400000001', 2, 2400.00, 'CONFIRMED', 'PAID', 1, 1),
('RES1718400000002', 1, 2200.00, 'PENDING', 'PENDING', 1, 2);

-- Insertion d'avis de test
INSERT INTO reviews (rating, comment, is_verified, user_id, voyage_id, reservation_id) VALUES
(5.0, 'Voyage magnifique! Paris est encore plus belle en vrai.', TRUE, 1, 1, 1),
(4.0, 'Très bon séjour, hôtel parfait et guide excellent.', TRUE, 1, 2, 2);

COMMIT;
