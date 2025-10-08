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
docker-compose down
./gradlew bootRun
┌────────────────────────────┐
│       Presentation         │ → REST Controllers
├────────────────────────────┤
│         Service            │ → Business Logic Layer
├────────────────────────────┤
│        Data Access         │ → Repositories / Databases
└────────────────────────────┘
# Clone the repository
git clone https://github.com/MariaIsabelGuerrero/enrollment-system-ms-2025.git

# Open in IntelliJ IDEA or VS Code
# Run Gradle sync to install dependencies
# Start each microservice via Gradle or Docker Compose
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/studentsdb
    username: user
    password: pass
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
server:
  port: 7001
./gradlew test

---

You can **copy this entire block** into your `README.md` file.  

If you want, I can also create a **more compact version** optimized for GitHub so that the important info fits **without scrolling too much**. Do you want me to do that?
