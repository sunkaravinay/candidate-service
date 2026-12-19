# Candidate Management Service

A RESTful Java / Spring Boot application for managing, searching, and filtering candidate records with persistent storage, input validation, centralized error handling, and automated tests.

## Tech Stack
- **Language:** Java 17
- **Framework:** Spring Boot 4.2.1 (Spring Web, Spring Data JPA, Bean Validation)
- **Database:** H2 (file-based for runtime persistence, in-memory for isolated tests)
- **Build Tool:** Maven (via included Maven Wrapper `mvnw`)
- **Testing:** JUnit 5, Mockito, Spring MockMvc

## Prerequisites
- Java 17 or higher (`java -version`)

## How to Run the Application

1. Clone the repository:
   ```bash
   git clone <your-repo-url>
   cd candidate-service