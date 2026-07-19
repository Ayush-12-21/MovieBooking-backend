# 🎬 Movie Ticket Booking System

A backend-only **Movie Ticket Booking System** built using **Spring Boot Microservices**. This project demonstrates core distributed systems concepts such as **Database per Service**, **API Gateway**, **JWT Authentication**, **Redis-based Seat Locking**, **Kafka Event-Driven Communication**, and the **Strategy Design Pattern** for payment processing.

---

# System Architecture

```
                        Client
                           │
                           ▼
                  API Gateway (8080)
                           │
     ┌───────────────┬───────────────┬───────────────┬───────────────┐
     ▼               ▼               ▼               ▼
 Auth Service   Movie Service   Booking Service   Payment Service
      │               │               │               │
 PostgreSQL      PostgreSQL      PostgreSQL      PostgreSQL
                      │               │
                    Redis      Redis + Kafka
                                       │
                                       ▼
                          Notification Service
                               (Kafka Consumer)
```

---

# Features

### Authentication Service
- User Registration & Login
- JWT Token Generation
- Role-Based Authorization
- Profile Management

### Movie Service
- Manage Movies
- Manage Theatres
- Manage Screens
- Manage Shows
- Seat Management
- Redis Caching

### Booking Service
- Seat Locking using Redis
- Booking Creation
- Booking History
- Booking Cancellation
- Kafka Event Publishing

### Payment Service
- Mock Payment Processing
- Strategy Pattern (UPI / Card / Wallet)
- Refund Support
- Booking Confirmation

### Notification Service
- Kafka Consumer
- Booking Notifications
- Payment Notifications
- Booking Cancellation Notifications

---

# Tech Stack

| Category | Technology |
|----------|------------|
| Language | Java 21 |
| Framework | Spring Boot |
| Security | Spring Security + JWT |
| Gateway | Spring Cloud Gateway |
| Database | PostgreSQL |
| Cache | Redis |
| Messaging | Apache Kafka |
| ORM | Spring Data JPA |
| Build Tool | Maven |
| Containerization | Docker & Docker Compose |

---

# Project Structure

```
movie-ticket-booking/
│
├── api-gateway/
├── auth-service/
├── booking-service/
├── movie-service/
├── payment-service/
├── notification-service/
├── common-library/
├── infra/
├── docker-compose.yml
└── README.md
```

---

# Microservices Overview

| Service | Responsibility | Port |
|----------|---------------|------|
| API Gateway | Routing, JWT Validation, Rate Limiting | 8080 |
| Auth Service | User Authentication & Authorization | 8081 |
| Movie Service | Movie, Theatre & Show Management | 8082 |
| Booking Service | Seat Locking & Booking Management | 8083 |
| Payment Service | Payment Processing | 8084 |
| Notification Service | Kafka Consumer for Notifications | 8085 |

---

# Distributed System Concepts Used

- Microservices Architecture
- API Gateway
- Database per Service
- REST-based Service Communication
- Redis Distributed Seat Locking
- Redis Caching
- Kafka Event-Driven Communication
- JWT Authentication
- Strategy Design Pattern
- Dockerized Deployment

---

# Seat Booking Workflow

1. User logs in and receives a JWT token.
2. User browses available movies and shows.
3. Booking Service locks selected seats using Redis.
4. Booking is created with `PENDING_PAYMENT` status.
5. Payment Service processes payment.
6. Booking Service confirms booking.
7. Kafka publishes booking/payment events.
8. Notification Service consumes events and sends notifications.

---

# Quick Start

## Clone Repository

```bash
git clone <repository-url>
cd movie-ticket-booking
```

## Start all services

```bash
docker compose up --build
```

## Stop all services

```bash
docker compose down
```

---

# API Modules

### Auth APIs
- Register
- Login
- Get Profile

### Movie APIs
- Movies
- Theatres
- Screens
- Shows
- Seats

### Booking APIs
- Lock Seats
- Book Tickets
- Booking History
- Cancel Booking

### Payment APIs
- Pay
- Refund
- Get Payment Details

---

# Design Patterns Used

- **Strategy Pattern** – Payment Methods
- **Repository Pattern** – Data Access Layer
- **Dependency Injection** – Spring Framework
- **Layered Architecture** – Controller → Service → Repository

---

# Future Improvements

- Email & SMS Notifications
- Payment Gateway Integration
- Service Discovery (Eureka)
- Circuit Breaker (Resilience4j)
- Kubernetes Deployment
- Monitoring with Prometheus & Grafana
- CI/CD Pipeline using GitHub Actions