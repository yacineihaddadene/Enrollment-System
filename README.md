# 🎓 Enrollment System — Microservices Project (2025)

A **Spring Boot microservices-based enrollment management system**, designed for educational institutions to manage students, courses, and enrollments efficiently.  
Built with **Java 17, Spring Boot 3, Gradle, and Docker Compose**, this system demonstrates distributed architecture, inter-service communication, and containerized deployment.

---

## 🌟 Overview

The Enrollment System provides a **modular and scalable backend** where each microservice manages a specific business domain:

- 🧑‍🎓 **Students Service** — Manages student profiles and personal data  
- 📘 **Courses Service** — Handles course catalog, descriptions, and credits  
- 🧾 **Enrollments Service** — Manages course registration and links students to courses  

The services communicate via **RESTful APIs** and can be run **independently** or together via Docker Compose.

---

## 🧩 Project Structure


---

## ⚙️ Tech Stack

| Layer            | Technology                     |
|-----------------|--------------------------------|
| Language         | Java 17                        |
| Framework        | Spring Boot 3.x                |
| Build Tool       | Gradle (Kotlin DSL)            |
| Containerization | Docker & Docker Compose        |
| Database         | H2 / PostgreSQL (service dependent) |
| Architecture     | Microservices (REST-based)     |
| Testing          | JUnit 5 & Mockito              |
| Configuration    | application.yml / environment variables |

---

## 🐳 Running the Project with Docker

Ensure Docker is installed and running.

1. Open a terminal in the project root folder:

```bash
cd enrollment-system-ms-2025-STUDENT-STARTER
