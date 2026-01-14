# VoyageConnect Postman Collection

Cette collection Postman contient tous les endpoints de l'API VoyageConnect pour tester facilement les fonctionnalités de l'application.

## Installation

1. Importer la collection `VoyageConnect.postman_collection.json` dans Postman
2. Configurer les variables d'environnement selon votre configuration

## Variables d'environnement

### Variables requises

- `baseUrl`: URL de base de l'API (ex: `http://localhost:8080`)
- `csrfToken`: Token CSRF (généré automatiquement)

### Variables optionnelles

- `voyageId`: ID d'un voyage existant (défaut: 1)
- `bookingId`: ID d'une réservation existante (défaut: 1)

## Structure de la collection

### 1. Authentication
- **Login**: Connexion utilisateur
- **Register User**: Inscription d'un nouvel utilisateur
- **Logout**: Déconnexion

### 2. Voyages
- **Get All Voyages**: Récupérer tous les voyages (paginé)
- **Get Voyage by ID**: Récupérer un voyage spécifique
- **Search Voyages**: Rechercher des voyages
- **Get Featured Voyages**: Récupérer les voyages en vedette
- **Check Availability**: Vérifier la disponibilité
- **Calculate Price**: Calculer le prix pour un nombre de participants
- **Create Voyage (Admin)**: Créer un nouveau voyage (admin requis)
- **Update Voyage (Admin)**: Mettre à jour un voyage (admin requis)
- **Delete Voyage (Admin)**: Supprimer un voyage (admin requis)

### 3. Bookings
- **Get User Bookings**: Récupérer les réservations de l'utilisateur
- **Create Booking**: Créer une nouvelle réservation
- **Cancel Booking**: Annuler une réservation

### 4. Users
- **Get User Profile**: Récupérer le profil utilisateur
- **Update User Profile**: Mettre à jour le profil
- **Change Password**: Changer le mot de passe
- **Get All Users (Admin)**: Récupérer tous les utilisateurs (admin requis)

### 5. Destinations
- **Get All Destinations**: Récupérer toutes les destinations
- **Get Popular Destinations**: Récupérer les destinations populaires

## Configuration de l'authentification

### 1. Connexion
1. Exécuter la requête **Login**
2. Postman stockera automatiquement les cookies de session

### 2. Token CSRF
Le token CSRF est généré automatiquement dans les scripts pré-requête. Pour les requêtes POST/PUT/DELETE, assurez-vous que l'en-tête `X-XSRF-TOKEN` est inclus.

## Tests automatiques

La collection inclut des tests automatiques qui vérifient :
- Codes de statut HTTP
- Validité des réponses JSON
- Présence de messages d'erreur

## Exemples d'utilisation

### Créer une réservation complète

1. **Login** avec les identifiants admin
2. **Get All Voyages** pour récupérer un voyageId
3. **Check Availability** pour vérifier les places disponibles
4. **Calculate Price** pour connaître le coût total
5. **Create Booking** pour finaliser la réservation

### Tester les endpoints admin

1. **Login** avec les identifiants admin (`admin` / `Admin123!`)
2. Utiliser les endpoints marqués "(Admin)" dans la section Voyages et Users

## Environnements

### Développement local
```
baseUrl: http://localhost:8080
```

### Docker
```bash
docker-compose up -d
baseUrl: http://localhost:8080
```

### Production
```
baseUrl: https://votre-domaine.com
```

## Dépannage

### Erreur 403 Forbidden
- Vérifiez que vous êtes bien connecté
- Vérifiez que le token CSRF est inclus dans les requêtes POST/PUT/DELETE

### Erreur 401 Unauthorized
- Exécutez la requête **Login** pour obtenir une session valide

### Erreur 404 Not Found
- Vérifiez que l'ID de ressource existe dans la base de données
- Utilisez les requêtes GET pour lister les ressources disponibles

## Scripts personnalisés

### Pré-requête
Le script pré-requête génère automatiquement un token CSRF si nécessaire.

### Tests
Les scripts de test vérifient la cohérence des réponses et peuvent être étendus selon vos besoins.

## Données de test

La collection utilise les données de test suivantes :
- Utilisateur admin: `admin` / `Admin123!`
- Voyage ID par défaut: `1`
- Booking ID par défaut: `1`

Ces données correspondent à celles créées dans `src/test/resources/test-data.sql`.
