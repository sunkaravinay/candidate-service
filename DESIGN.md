# Technical Design & Architecture

## 1. Architecture Overview
The application follows a **layered architecture** (`Controller → Service → Repository → Database`) with strict separation between API contracts and persistence models:

- **Controller (`CandidateController`):** Handles HTTP routing, request validation (`@Valid`), pagination caps (`MAX_PAGE_SIZE = 100`), and status codes.
- **Service (`CandidateService`):** Owns business logic, email normalization, duplicate-email checks, experience-range validation, `@Transactional` boundaries, and structured SLF4J logging.
- **Repository (`CandidateRepository` & `CandidateSpecification`):** Uses Spring Data JPA and JPA `Specification` to build dynamic, composable, type-safe SQL queries for arbitrary combinations of search and filter parameters.
- **DTOs (`CandidateRequestDTO`, `CandidateResponseDTO`):** Prevents exposing internal JPA entities directly, protecting against mass-assignment vulnerabilities and decoupling API responses from schema changes.
- **Error Handling (`GlobalExceptionHandler`):** Uses `@RestControllerAdvice` to return consistent JSON error responses (`timestamp`, `status`, `error`, `message`, `fieldErrors`) for `400`, `404`, `409`, and `500` errors.

## 2. Data Modelling & Database Decisions
- **Core Entity (`candidates` table):** Stores candidate profile fields, `status` (stored as `ENUM` string for readability and safe enum reordering), and audit timestamps (`createdAt`, `updatedAt`).
- **Skills (`candidate_skills` table):** Modeled via `@ElementCollection` so each candidate can hold multiple normalized skills and be filtered cleanly via SQL joins (`criteriaQuery.distinct(true)` prevents duplicate rows).
- **Indexing:** Added explicit indexes on `email` (unique), `status`, `location`, and `experience_years` to speed up common recruiting filter queries.
- **Persistence Choice:** File-based H2 (`jdbc:h2:file:./data/candidatesdb`) provides zero-setup local persistence for reviewers, while tests run against an isolated in-memory H2 instance (`jdbc:h2:mem:testdb`). Because all queries use standard JPA, migrating to PostgreSQL requires only swapping the driver and datasource properties.

## 3. Security, Performance & Testing Practices
- **Security:** Parameterized JPA/Criteria queries prevent SQL injection; strict Jakarta Bean Validation guards against malformed inputs; generic `500` responses avoid leaking internal stack traces.
- **Performance:** Pagination is enforced with a hard cap (`size <= 100`), `spring.jpa.open-in-view=false` avoids holding database connections open during serialization, and read operations use `@Transactional(readOnly = true)`.
- **Testing:** Two test layers—fast **unit tests** (`CandidateServiceTest` with Mockito) for isolated business rules and **integration tests** (`CandidateControllerIntegrationTest` with `MockMvc`) verifying the full HTTP-to-database flow.

---

## 4. Evolving the System for High Scale (Growth Plan)

If the application grows to millions of candidate records and thousands of concurrent recruiters, I would evolve it across the following dimensions:

1. **Database Tier (PostgreSQL + Scaling Reads/Writes):**
    - Migrate from H2 to **PostgreSQL** with tuned connection pooling (HikariCP).
    - Introduce **composite indexes** (e.g., `(status, location, experience_years)`) based on real query patterns and add **read replicas** to offload search/view traffic from the primary write node.
    - Normalize `skills` into a dedicated `skills` master table with a many-to-many join table and a GIN/trigram index.
    - Replace offset pagination (`page`/`size`) with **cursor/keyset pagination** to avoid slow deep-page scans.

2. **Dedicated Search Engine (Elasticsearch / OpenSearch):**
    - Relational `LIKE '%query%'` queries degrade at millions of rows.
    - Index candidate profiles into **Elasticsearch / OpenSearch** for sub-100ms full-text search, fuzzy typo tolerance, synonym matching (e.g., "JS" ↔ "JavaScript"), and faceted filtering.
    - Keep the search index synced asynchronously via **Change Data Capture (Debezium + Kafka)** or domain events using the Transactional Outbox pattern.

3. **Caching (Redis):**
    - Cache frequently accessed candidate profiles and common filter results in **Redis** with short TTLs and cache invalidation on updates/deletes.

4. **Application & API Scalability:**
    - Run multiple stateless service instances behind a **Load Balancer** (Kubernetes / AWS ECS) with horizontal autoscaling.
    - Add **API Gateway** features: rate limiting, JWT/OAuth2 authentication, and Role-Based Access Control (RBAC) for recruiter/admin permissions.
    - Introduce **optimistic locking** (`@Version`) on `Candidate` to prevent concurrent recruiter edits from overwriting each other.

5. **Observability & Operations:**
    - Ship structured JSON logs to a centralized stack (ELK / Grafana Loki), expose metrics via **Spring Boot Actuator + Micrometer + Prometheus**, and add **OpenTelemetry** distributed tracing to pinpoint slow queries.
    - Manage schema migrations deterministically using **Flyway** or **Liquibase** instead of `hibernate.ddl-auto=update`.