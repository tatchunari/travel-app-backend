# ✈️ TravelTrip Backend (Spring Boot API)

This repository contains the backend service for the **TravelTrip** application, built using **Spring Boot (Java 21)**.  
It handles **data persistence**, **JWT-based authentication**, and **REST API operations**.

---

## 💻 Tech Stack

| Component     | Technology                | Details                                      |
|--------------|----------------------------|----------------------------------------------|
| **Framework** | Spring Boot 3              | Java 21, Maven                                |
| **Database**  | PostgreSQL                 | Hosted on Neon (Cloud)                        |
| **Security**  | Spring Security            | OAuth2 Resource Server (JWT Validation)       |
| **Deployment**| Docker & Render            | Containerized deployment using Docker Hub     |

### 🌐 Live API Endpoint
**https://travel-backend-api.onrender.com/api/**

---

# 🛠️ Local Development Setup (Docker)

To run the backend locally, you will use **Docker Compose** to start both:
- A local PostgreSQL database
- The Spring Boot backend container

### **Prerequisites**
- Java 21
- Docker Desktop (running)
- Git

---

## 1. Configuration Sync

Ensure the database credentials in `docker-compose.yml` match your local  
`application.properties` or `application.yml`.

Example database environment variables:

```yaml
SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/traveldb
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres
```

## 2. Build and run container
```bash
docker-compose up --build -d
```
📍 Local API Base URL:
http://localhost:8081/api
## 3. Verify Application Logs
```bash
docker-compose logs backend -f
``` 
## 📘 API Endpoints Reference
### Public Endpoints (No Authentication)
| Method | Endpoint                   | Description                                 | Auth |
|--------|-----------------------------|---------------------------------------------|------|
| GET    | /api/public/trips          | Get all public trips (supports ?search=).   | No   |
| GET    | /api/public/trips/{id}     | Get a single public trip.                   | No   |

### Protected Endpoints (JWT Required)
| Method | Endpoint                | Description                                   | Auth |
|--------|--------------------------|-----------------------------------------------|------|
| GET    | /api/trips/my-trips     | Retrieve trips belonging to the logged-in user | Yes |
| POST   | /api/trips              | Create or update a trip                        | Yes |
| DELETE | /api/trips/{id}         | Delete a trip (requires ownership)             | Yes |

## Deployment (Render)
The backend is deployed on Render Web Service, pulling its Docker image from Docker Hub.

Docker Hub Repo :
`tatchunari/travel-backend`

**Required Environment Variables on Render:**
```nginx
SPRING_DATASOURCE_URL
SPRING_DATASOURCE_USERNAME
SPRING_DATASOURCE_PASSWORD
```
(matching your Neon PostgreSQL credentials)

## 📦Project Structure
```
src/
 ├─ main/
 │   ├─ java/com/travel/backend/
 │   │   ├─ controller/
 │   │   ├─ service/
 │   │   ├─ model/
 │   │   ├─ dto/
 │   │   ├─ repository/
 │   │   └─ config/
 │   └─ resources/
 │       ├─ application.yml
 │       └─ static/
```
**For Frontend Part**
Please refer to this repo : https://github.com/tatchunari/travel-app-frontend

Developed by Orathai Saengsoemsap



