# Travel Platform: Notification Service

The Notification Service is a core, event-driven microservice within the Travel Platform architecture. It acts as an asynchronous consumer that listens to domain events from other microservices (such as Bookings and Itineraries) via Apache Kafka. It is responsible for generating, storing, and securely serving notifications to end users.

## Features

* **Event-Driven Architecture**: Fully decoupled from other services, reacting to domain events in real-time using Apache Kafka.
* **Automated Deserialization**: Dynamically consumes multiple event schemas (`BookingEventDto`, `ItineraryEventDto`) from different topics using Spring Boot's native JSON deserialization.
* **Secure API**: Protected by Spring Security and OAuth2 Resource Server. Validates JWTs (e.g., from Keycloak) and strictly enforces access control to prevent IDOR (Insecure Direct Object Reference) vulnerabilities.
* **Data Privacy**: Prevents entity leakage by strictly mapping internal JPA Entities to external DTOs before responding to client requests.
* **Reliable Persistence**: Stores notification history in a highly available PostgreSQL database.

---

##️ Tech Stack

* **Java** (17+)
* **Spring Boot** (3.x)
    * Spring Web
    * Spring Data JPA
    * Spring Kafka
    * Spring Security (OAuth2 Resource Server)
* **PostgreSQL** (Database)
* **Apache Kafka** (Message Broker)
* **Lombok** (Boilerplate reduction)

---

## Event Flow & Architecture

1. The **Booking Service** or **Itinerary Service** performs a business action (e.g., creating a booking).
2. The producer service publishes an event to a specific Kafka topic (`booking-events` or `itinerary-events`).
3. The **Notification Service** (`NotificationEventListener`) consumes the event asynchronously.
4. The service generates a human-readable notification message and persists it to the PostgreSQL database.
5. Client applications (Web/Mobile) fetch the user's notifications via the secured REST API.

---

## Getting Started

### Prerequisites

* Java 17 or higher
* Gradle
* PostgreSQL instance running
* Apache Kafka broker running (e.g., via Docker Compose)
* An OAuth2 Provider (e.g., Keycloak) running for token validation

### Environment Variables

Configure the following variables in your environment or `application.yml` before starting the service:

| Variable | Description | Default / Example |
| :--- | :--- | :--- |
| `SPRING_DATASOURCE_URL` | PostgreSQL connection URL | `jdbc:postgresql://localhost:5432/travel_notifications` |
| `SPRING_DATASOURCE_USERNAME` | Database username | `postgres` |
| `SPRING_DATASOURCE_PASSWORD` | Database password | `password` |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka broker addresses | `localhost:9092` |
| `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI` | Identity Provider URL | `http://localhost:8080/realms/travel-realm` |

### Running the Application

To build and run the application using Gradle:

```bash
./gradlew clean build
./gradlew bootRun
```

---

## 📡 API Documentation

### Get User Notifications
Retrieves a list of notifications for the authenticated user.

* **URL**: `/api/v1/notifications/user/{userId}`
* **Method**: `GET`
* **Auth Required**: Yes (`Bearer Token`)

**Security Note:** The `userId` in the path must match the `sub` (subject) claim of the provided JWT token. Requests for other users' IDs will result in a `403 Forbidden` response.

**Success Response:**
* **Code**: `200 OK`
* **Content:**
```json
[
  {
    "uuid": "e3b0c442-989b-464c-8650-8b1b59a93ab1",
    "userId": "123e4567-e89b-12d3-a456-426614174000",
    "title": "Booking Confirmed",
    "message": "Your booking has been successfully created.",
    "type": "BOOKING_CONFIRMED",
    "status": "PENDING",
    "createdAt": "2023-10-27T10:00:00Z"
  }
]
```

---

## Kafka Contracts

The Notification Service listens to the following topics. To ensure successful integration, upstream services must publish JSON payloads matching these structures.

### Topic: `booking-events`
Triggered when a booking is created or updated.

```json
{
  "bookingId": "uuid",
  "userId": "uuid",
  "poiId": "uuid",
  "status": "CREATED", 
  "timestamp": 1698400000000
}
```

### Topic: `itinerary-events`
Triggered when an itinerary is created or updated.

```json
{
  "itineraryId": "uuid",
  "userId": "uuid",
  "status": "UPDATED",
  "timestamp": 1698400000000
}
```