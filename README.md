# Hospital Management System

Role-based REST API built with Spring Boot, Spring Security (JWT), JPA/Hibernate, MySQL and Docker.

## Features
- Admin, doctor and patient roles
- 30-minute appointment booking with row locking against double booking
- Medical records and prescriptions, visible only to the patient and treating doctor
- Confirmation emails sent after commit (Mailpit for local testing)
- AOP timing logs

## Run
    cp .env.example .env      # then set your own values
    docker compose up --build

API: http://localhost:8080, test mailbox: http://localhost:8025

## Test
    MSYS_NO_PATHCONV=1 docker run --rm -v "$PWD":/app -w /app maven:3.9-eclipse-temurin-21 mvn test

(`MSYS_NO_PATHCONV=1` is only needed in Git Bash. Tests use in-memory H2, not MySQL.)

## Endpoints
| Method | Path | Who |
|---|---|---|
| POST | /api/auth/register, /api/auth/login | anyone |
| POST | /api/admin/doctors | admin |
| POST | /api/appointments | patient |
| GET | /api/appointments | signed in (own only) |
| DELETE | /api/appointments/{id} | owner or admin |
| POST | /api/appointments/{id}/record | treating doctor |
| GET | /api/appointments/{id}/record | that patient or doctor |
