# AI-Assisted Development Report

## 1. Where AI Was Used
AI (Google Gemini) was used as a pair-programming assistant across:
- **Architecture & Planning:** Structuring the layered Spring Boot layout, choosing JPA Specifications for dynamic multi-criteria filtering, and mapping assignment requirements to REST endpoints.
- **Boilerplate Scaffolding:** Drafting the initial `Candidate` entity, DTOs, `CandidateSpecification`, `GlobalExceptionHandler`, `CandidateService`, and `CandidateController`.
- **Test Authoring:** Generating initial JUnit 5 + Mockito unit test cases and `MockMvc` integration test flows.
- **Debugging Environment Issues:** Troubleshooting IntelliJ Maven sync (`ArtifactHandlerManager` Guice error), Lombok annotation processing, port conflicts, and H2 test file-locking.
- **Documentation Drafting:** Structuring `README.md` and `DESIGN.md`.

## 2. How AI Output Was Validated
- **Compilation & Startup Checks:** Compiled the project in IntelliJ and via `.\mvnw`, inspecting Hibernate startup logs to verify generated table schemas, foreign keys, and indexes.
- **Automated Testing:** Executed `.\mvnw test` and verified all 7 tests (unit, integration, and context load) passed with zero failures.
- **Code Review:** Reviewed every generated class to verify package paths, validation constraints, HTTP status codes, and transactional boundaries.

## 3. Changes Made to AI-Generated Output
- **Package Alignment:** Adjusted package declarations to match the generated Maven artifact package (`com.candidatemanager.candidate_service`).
- **Port & JPA Tuning:** Changed `server.port` to `8081` due to a local port 8080 conflict and explicitly set `spring.jpa.open-in-view=false` after noticing Spring's startup warning in the logs.
- **Isolated Test Database:** Added a dedicated `src/test/resources/application.properties` using in-memory H2 (`jdbc:h2:mem:testdb`) after the initial integration tests failed due to a file lock on the runtime H2 database.

## 4. Where AI Recommendations Were Not Followed (and Why)
- **JDK Upgrade (Java 21/25):** AI initially suggested installing JDK 21 or 25. I kept my existing **Java 17** installation since Spring Boot 4.2.1 supports Java 17, avoiding unnecessary setup risk.
- **Docker / PostgreSQL Setup:** AI suggested PostgreSQL via Docker as an option. I chose **file-based H2** so any reviewer can clone and run the project with a single command and zero external dependencies, while keeping the persistence layer JPA-standard for easy migration.
- **Swagger / Springdoc Dependency:** AI suggested adding `springdoc-openapi-starter-webmvc-ui`. I intentionally omitted it to avoid potential version incompatibilities with Spring Boot 4.2.1 and documented clear `curl` examples in `README.md` instead.