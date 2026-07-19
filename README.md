# 🏋️ AI-Powered Fitness Platform

A modern, cloud-native microservices-based fitness application that leverages AI to provide personalized workout recommendations and tracks user fitness activities in real-time.

## 📋 Table of Contents

- [Features](#features)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [API Documentation](#api-documentation)
- [Services](#services)

## ✨ Features

- **User Management**: Secure user registration and authentication with role-based access control
- **Activity Tracking**: Real-time fitness activity logging with MongoDB persistence
- **Event-Driven Messaging**: Kafka pipeline streams activity events from Activity Service to AI Service for async processing
- **AI-Powered Recommendations**: Google Gemini AI integration for personalized fitness suggestions
- **Service Discovery**: Netflix Eureka for automatic service registration and discovery
- **API Gateway**: Centralized request routing with OAuth2/Keycloak security
- **Centralized Config**: Spring Cloud Config Server for environment-specific configurations
- **Real-time Analytics**: Dashboard with fitness metrics and progress tracking
- **Responsive UI**: React.js frontend with protected routes and real-time updates

## 🏗️ Architecture

```
Postman/Frontend
       │ Bearer token
       ▼
    Gateway ──────► Keycloak (auth check)
       │
       ├──► User Service ──► PostgreSQL/MySQL
       │
       └──► Activity Service ──► MongoDB (activity)
                  │
                  ▼
                Kafka
                  │
                  ▼
            AI Service ──► MongoDB (AI)
                  │
                  ▼
          Google Gemini (external)

Eureka registers: Gateway, User Service, Activity Service, AI Service
Config Server: centralized repo of config files for all services
                (each service pulls its config from here on startup)
```

**Notes on the flow (per current architecture):**
- Gateway sits in front of everything and checks auth via **Keycloak** directly (Bearer Token) before routing.
- **Activity Service** doesn't call AI Service directly — it publishes events to **Kafka**, which AI Service consumes. This is async, not a direct REST call.
- **Activity Service** and **AI Service** each have their **own separate MongoDB instance** — these are not shared.
- **Google Gemini** is an external third-party API call from AI Service, not part of the internal service mesh.
- **Eureka** is the registry all four core services (Gateway, User, Activity, AI) register with — it's not just for User/Activity/AI.

## 🛠️ Tech Stack

### Backend

- **Framework**: Spring Boot 4.1.0, Spring Cloud 2025.1.2
- **Language**: Java 21
- **Databases**: PostgreSQL/MySQL (Users), MongoDB — separate instances for Activity Service and AI Service
- **Messaging**: Apache Kafka (Activity → AI Service event streaming)
- **Service Discovery**: Netflix Eureka
- **API Gateway**: Spring Cloud Gateway
- **Authentication**: OAuth2 with Keycloak (Bearer Token, checked at Gateway)
- **AI Integration**: Google Gemini API (external)
- **Build Tool**: Maven

### Frontend

- **Framework**: React.js
- **HTTP Client**: Axios
- **UI Components**: React Router (protected routes)

## 📁 Project Structure

```
├── gateway/                    # API Gateway Service
│   └── src/main/java/
│       └── com/fitness/gateway/
│           ├── GatewayApplication.java
│           ├── securityConfig.java
│           └── keycloakUserSyncFilter.java
│
├── userService/                # User Management Service
│   └── src/main/java/
│       └── com/fitness/userservice/
│           ├── UserServiceApplication.java
│           ├── Controller/
│           ├── Service/
│           ├── Repository/
│           ├── Entity/
│           └── DTO/
│
├── activityService/            # Activity Tracking Service
│   └── src/main/java/
│       └── com/example/activityService/
│           ├── ActivityServiceApplication.java
│           ├── Controller/
│           ├── Service/
│           ├── Entity/
│           └── Repository/
│
├── aiservice/                  # AI Recommendation Service
│   └── src/main/java/
│       └── com/example/aiservice/
│           ├── AiserviceApplication.java
│           ├── Controller/
│           ├── Service/
│           │   ├── GeminiService.java
│           │   ├── RecommendationService.java
│           │   └── ActivityMessageListener.java
│           └── Repository/
│
├── eureka/                     # Service Registry
│   └── src/main/java/
│       └── com/example/eureka/
│           └── EurekaApplication.java
│
└── configserver/                # Centralized Config Server
    └── src/main/java/
        └── com/example/configserver/
            └── ConfigserverApplication.java
```

## 🚀 Getting Started

### Prerequisites

- Java 21+
- Maven 3.8+
- MongoDB
- PostgreSQL
- Apache Kafka
- Keycloak (for authentication)
- Google Gemini API Key

### Installation & Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd Full-stack+microservice
   ```

2. **Start Eureka (Service Registry)**
   ```bash
   cd eureka
   mvn spring-boot:run
   ```
   Eureka Dashboard: http://localhost:8761

3. **Start Config Server**
   ```bash
   cd configserver
   mvn spring-boot:run
   ```

4. **Start User Service**
   ```bash
   cd userService
   mvn spring-boot:run
   ```

5. **Start Activity Service**
   ```bash
   cd activityService
   mvn spring-boot:run
   ```

6. **Start AI Service**
   ```bash
   cd aiservice
   mvn spring-boot:run
   ```

7. **Start API Gateway**
   ```bash
   cd gateway
   mvn spring-boot:run
   ```

8. **Environment Variables**

   Create `.env` files in each service:
   ```
   GEMINI_API_KEY=your_api_key
   DATABASE_URL=your_db_url
   MONGODB_URI=your_mongodb_uri
   KEYCLOAK_SERVER_URL=your_keycloak_url
   ```

## 📡 API Documentation

### User Service

- `POST /api/users/register` - Register a new user
- `GET /api/users/{id}` - Get user details
- `PUT /api/users/{id}` - Update user profile

### Activity Service

- `POST /api/activities` - Log a fitness activity
- `GET /api/activities/{userId}` - Get user activities
- `GET /api/activities/{userId}/stats` - Get fitness statistics

### AI Service

- `POST /api/recommendations` - Get AI fitness recommendations
- `GET /api/recommendations/{userId}` - Get recommendation history

## 🤖 Key Features

### 1. AI-Powered Recommendations

Uses Google Gemini AI with prompt engineering to analyze user activity patterns and generate personalized fitness improvement suggestions.

### 2. Secure Authentication

OAuth2/Keycloak integration provides:

- JWT token-based authentication
- Role-based access control
- User synchronization across services

### 3. Event-Driven Service Communication

- Activity Service publishes activity events to **Kafka** rather than calling AI Service directly
- AI Service consumes from Kafka (`ActivityMessageListener`) and triggers Gemini-based recommendation generation
- Decouples activity logging from AI processing — AI Service downtime doesn't block activity writes
- Synchronous calls (e.g. Gateway → User Service) still use REST/WebClient where direct request-response is needed

### 4. Centralized Configuration

Config Server holds a centralized repository of configuration files for every service. Each service pulls its config from here on startup rather than bundling it locally — covering:

- Environment-specific properties
- Database connections
- API keys and credentials
- Feature flags

## 🔐 Security

- **Authentication**: OAuth2 with Keycloak — Gateway checks every request against Keycloak directly using a Bearer Token
- **Authorization**: Role-based access control (RBAC)
- **API Gateway**: Centralized security filter; Keycloak sits as a direct dependency off the Gateway, not buried in service config
- **Secrets Management**: Externalized via Config Server
- **User Sync Filter**: Automatic user data synchronization from Keycloak

## 📊 Monitoring & Observability

- **Service Discovery**: Eureka Dashboard
- **Metrics**: Spring Boot Actuator endpoints
- **Logging**: Centralized logging across services
- **Config Refresh**: Dynamic property updates without restart

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 👤 Author `anshuldeoli04`

Created as a full-stack microservices learning project.

Feel free to star ⭐ this repository if you found it helpful
