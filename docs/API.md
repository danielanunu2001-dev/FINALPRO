# VoyageConnect API Documentation

## Overview

VoyageConnect provides a comprehensive REST API for managing travel bookings, users, voyages, and more. This documentation covers all available endpoints, authentication methods, and usage examples.

## Base URL

```
Production: https://api.voyageconnect.com/api/v1
Development: http://localhost:8080/api/v1
```

## Authentication

### Session-based Authentication (Web)

Use standard form-based authentication for web applications:

```http
POST /auth/login
Content-Type: application/x-www-form-urlencoded

username=admin&password=Admin123!
```

### Token-based Authentication (API)

For API access, include the session cookie in subsequent requests:

```http
GET /api/v1/voyages
Cookie: JSESSIONID=your-session-id
```

### CSRF Protection

All POST, PUT, DELETE, and PATCH requests must include a CSRF token:

```http
X-XSRF-TOKEN: your-csrf-token
```

## Response Format

All API responses follow a consistent JSON format:

### Success Response

```json
{
  "data": {
    // Response data
  },
  "message": "Operation successful",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### Error Response

```json
{
  "error": {
    "code": "RESOURCE_NOT_FOUND",
    "message": "Voyage not found",
    "details": "Voyage with ID 999 does not exist"
  },
  "timestamp": "2024-01-15T10:30:00Z"
}
```

## Rate Limiting

API endpoints are rate-limited to prevent abuse:

- General endpoints: 10 requests per second
- Authentication endpoints: 1 request per second
- Payment webhooks: No rate limiting

## Endpoints

### Authentication

#### Login

```http
POST /auth/login
Content-Type: application/x-www-form-urlencoded

username={username}&password={password}
```

**Response:**
```json
{
  "user": {
    "id": 1,
    "username": "admin",
    "email": "admin@voyageconnect.com",
    "roles": ["ADMIN"]
  },
  "message": "Login successful"
}
```

#### Register

```http
POST /auth/register
Content-Type: application/json
X-XSRF-TOKEN: {csrf-token}

{
  "username": "newuser",
  "email": "user@example.com",
  "password": "Password123!",
  "confirmPassword": "Password123!",
  "firstName": "John",
  "lastName": "Doe",
  "phoneNumber": "+33612345678",
  "dateOfBirth": "1990-01-01",
  "acceptTerms": true
}
```

#### Logout

```http
POST /logout
```

### Voyages

#### Get All Voyages

```http
GET /api/v1/voyages?page=0&size=10&sort=startDate,desc
```

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "title": "Séjour à Paris",
      "description": "Découvrez la ville lumière",
      "price": 999.99,
      "originalPrice": null,
      "discountPercentage": null,
      "startDate": "2024-07-01T10:00:00Z",
      "endDate": "2024-07-08T18:00:00Z",
      "durationDays": 7,
      "difficultyLevel": "Facile",
      "maxParticipants": 20,
      "currentParticipants": 5,
      "isActive": true,
      "isFeatured": true,
      "rating": 4.5,
      "reviewCount": 10,
      "destination": {
        "id": 1,
        "city": "Paris",
        "country": "France"
      },
      "hotels": [
        {
          "id": 1,
          "name": "Hôtel de Paris",
          "stars": 5
        }
      ],
      "flights": [
        {
          "id": 1,
          "flightNumber": "AF123",
          "airline": "Air France"
        }
      ]
    }
  ],
  "pageable": {
    "page": 0,
    "size": 10,
    "sort": "startDate,desc"
  },
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

#### Get Voyage by ID

```http
GET /api/v1/voyages/{id}
```

#### Search Voyages

```http
GET /api/v1/voyages/search?q={query}&page=0&size=10
```

**Query Parameters:**
- `q`: Search term (optional)
- `minPrice`: Minimum price (optional)
- `maxPrice`: Maximum price (optional)
- `startDate`: Start date filter (optional)
- `endDate`: End date filter (optional)
- `duration`: Duration in days (optional)
- `difficultyLevel`: Difficulty level (optional)
- `destinationId`: Destination ID (optional)
- `page`: Page number (default: 0)
- `size`: Page size (default: 10)
- `sort`: Sort field and direction (default: startDate,desc)

#### Get Featured Voyages

```http
GET /api/v1/voyages/featured?page=0&size=5
```

#### Check Availability

```http
GET /api/v1/voyages/{id}/availability?participants={count}
```

**Response:**
```json
{
  "available": true,
  "availablePlaces": 15,
  "totalPlaces": 20,
  "message": "15 places available"
}
```

#### Calculate Price

```http
GET /api/v1/voyages/{id}/price?participants={count}&options={optionIds}
```

**Response:**
```json
{
  "price": 1999.98,
  "currency": "EUR",
  "participants": 2,
  "basePrice": 999.99,
  "optionsPrice": 0.00,
  "discount": 0.00
}
```

#### Create Voyage (Admin Only)

```http
POST /api/v1/voyages
Content-Type: application/json
X-XSRF-TOKEN: {csrf-token}

{
  "title": "Nouveau Voyage",
  "description": "Description du voyage",
  "price": 1299.99,
  "startDate": "2024-08-01T10:00:00Z",
  "endDate": "2024-08-08T18:00:00Z",
  "durationDays": 7,
  "difficultyLevel": "Moyen",
  "maxParticipants": 15,
  "isActive": true,
  "isFeatured": false,
  "destinationId": 1,
  "hotelIds": [1],
  "flightIds": [1]
}
```

#### Update Voyage (Admin Only)

```http
PUT /api/v1/voyages/{id}
Content-Type: application/json
X-XSRF-TOKEN: {csrf-token}

{
  "title": "Voyage Modifié",
  "description": "Description mise à jour",
  "price": 1499.99,
  "version": 1
}
```

#### Delete Voyage (Admin Only)

```http
DELETE /api/v1/voyages/{id}
X-XSRF-TOKEN: {csrf-token}
```

### Bookings

#### Get User Bookings

```http
GET /api/v1/bookings?page=0&size=10&status=CONFIRMED
```

#### Create Booking

```http
POST /api/v1/bookings
Content-Type: application/json
X-XSRF-TOKEN: {csrf-token}

{
  "voyageId": 1,
  "participants": 2,
  "participantDetails": [
    {
      "firstName": "John",
      "lastName": "Doe",
      "email": "john@example.com",
      "phone": "+33612345678",
      "birthDate": "1990-01-01"
    },
    {
      "firstName": "Jane",
      "lastName": "Doe",
      "email": "jane@example.com",
      "phone": "+33687654321",
      "birthDate": "1992-05-15"
    }
  ],
  "specialRequests": "Chambre avec vue",
  "paymentMethod": "stripe"
}
```

#### Cancel Booking

```http
PATCH /api/v1/bookings/{id}/cancel
Content-Type: application/json
X-XSRF-TOKEN: {csrf-token}

{
  "status": "CANCELLED",
  "cancellationReason": "Annulation pour raison personnelle"
}
```

### Users

#### Get User Profile

```http
GET /api/v1/users/profile
```

#### Update User Profile

```http
PUT /api/v1/users/profile
Content-Type: application/json
X-XSRF-TOKEN: {csrf-token}

{
  "firstName": "John Updated",
  "lastName": "Doe Updated",
  "phoneNumber": "+33699999999"
}
```

#### Change Password

```http
PUT /api/v1/users/change-password
Content-Type: application/json
X-XSRF-TOKEN: {csrf-token}

{
  "currentPassword": "OldPassword123!",
  "newPassword": "NewPassword123!",
  "confirmPassword": "NewPassword123!"
}
```

#### Get All Users (Admin Only)

```http
GET /api/v1/users?page=0&size=10&role=CLIENT
```

### Destinations

#### Get All Destinations

```http
GET /api/v1/destinations?page=0&size=20
```

#### Get Popular Destinations

```http
GET /api/v1/destinations/popular
```

## Error Codes

| Code | Description |
|------|-------------|
| `RESOURCE_NOT_FOUND` | Requested resource does not exist |
| `DUPLICATE_RESOURCE` | Resource already exists |
| `VALIDATION_ERROR` | Request validation failed |
| `BUSINESS_RULE_VIOLATION` | Business rule violation |
| `UNAUTHORIZED` | Authentication required |
| `FORBIDDEN` | Insufficient permissions |
| `RATE_LIMIT_EXCEEDED` | Too many requests |
| `INTERNAL_SERVER_ERROR` | Server error |

## HTTP Status Codes

| Status | Description |
|--------|-------------|
| `200 OK` | Request successful |
| `201 Created` | Resource created successfully |
| `204 No Content` | Request successful, no content returned |
| `400 Bad Request` | Invalid request parameters |
| `401 Unauthorized` | Authentication required |
| `403 Forbidden` | Insufficient permissions |
| `404 Not Found` | Resource not found |
| `409 Conflict` | Resource conflict |
| `429 Too Many Requests` | Rate limit exceeded |
| `500 Internal Server Error` | Server error |

## Pagination

All list endpoints support pagination with the following parameters:

- `page`: Page number (0-based, default: 0)
- `size`: Page size (default: 10, max: 100)
- `sort`: Sort field and direction (format: field,direction)

**Example:**
```http
GET /api/v1/voyages?page=0&size=20&sort=price,asc
```

## Sorting

Most endpoints support sorting on multiple fields:

**Single field:**
```http
GET /api/v1/voyages?sort=price,asc
```

**Multiple fields:**
```http
GET /api/v1/voyages?sort=price,asc&sort=title,desc
```

## Filtering

Many endpoints support filtering:

```http
GET /api/v1/voyages?minPrice=500&maxPrice=1500&difficultyLevel=Facile
```

## Webhooks

### Payment Webhooks

#### Stripe Webhook

```http
POST /api/v1/payments/stripe/webhook
Content-Type: application/json

{
  "id": "evt_1234567890",
  "type": "payment_intent.succeeded",
  "data": {
    "object": {
      "id": "pi_1234567890",
      "amount": 99999,
      "currency": "eur",
      "status": "succeeded"
    }
  }
}
```

## SDK Examples

### JavaScript/Node.js

```javascript
const axios = require('axios');

class VoyageConnectAPI {
  constructor(baseURL, sessionCookie) {
    this.client = axios.create({
      baseURL,
      headers: {
        'Cookie': `JSESSIONID=${sessionCookie}`
      }
    });
  }

  async getVoyages(page = 0, size = 10) {
    const response = await this.client.get(`/voyages?page=${page}&size=${size}`);
    return response.data;
  }

  async createBooking(bookingData) {
    const response = await this.client.post('/bookings', bookingData);
    return response.data;
  }
}
```

### Python

```python
import requests

class VoyageConnectAPI:
    def __init__(self, base_url, session_id):
        self.base_url = base_url
        self.session = requests.Session()
        self.session.cookies.set('JSESSIONID', session_id)

    def get_voyages(self, page=0, size=10):
        response = self.session.get(f'{self.base_url}/voyages', params={
            'page': page,
            'size': size
        })
        return response.json()

    def create_booking(self, booking_data):
        response = self.session.post(f'{self.base_url}/bookings', json=booking_data)
        return response.json()
```

## Testing

Use the provided Postman collection for API testing:

1. Import `postman/VoyageConnect.postman_collection.json`
2. Set environment variables:
   - `baseUrl`: API base URL
   - `csrfToken`: CSRF token
3. Run authentication requests first
4. Use the collection for testing all endpoints

## Support

For API support and questions:
- Documentation: [API Wiki](https://github.com/voyageconnect/voyageconnect/wiki)
- Issues: [GitHub Issues](https://github.com/voyageconnect/voyageconnect/issues)
- Email: api-support@voyageconnect.com

---

*Last updated: January 15, 2024*
