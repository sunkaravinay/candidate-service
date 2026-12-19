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
   git clone https://github.com/sunkaravinay/candidate-service.git
   cd candidate-service
   ```
2. Start the server:
   - **Windows (PowerShell):** `.\mvnw spring-boot:run`
   - **macOS / Linux:** `./mvnw spring-boot:run`

The application starts on **`http://localhost:8081`**.
- **Database Persistence:** Data is stored in `./data/candidatesdb.mv.db` and persists across restarts.
- **H2 Console:** Available at `http://localhost:8081/h2-console` (JDBC URL: `jdbc:h2:file:./data/candidatesdb`, User: `sa`, Password: *(blank)*).

## How to Run Automated Tests
- **Windows (PowerShell):** `.\mvnw test`
- **macOS / Linux:** `./mvnw test`

## API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/candidates` | Create a new candidate (`201 Created`) |
| `GET` | `/api/v1/candidates/{id}` | Get candidate by ID (`200 OK` / `404 Not Found`) |
| `PUT` | `/api/v1/candidates/{id}` | Update candidate details (`200 OK`) |
| `DELETE` | `/api/v1/candidates/{id}` | Delete a candidate (`204 No Content`) |
| `GET` | `/api/v1/candidates` | Search, multi-criteria filter, sort, and paginate (`200 OK`) |

### Search & Filter Query Parameters (`GET /api/v1/candidates`)
- `q` – Case-insensitive search across first name, last name, email, and skills
- `location` – Partial, case-insensitive location match
- `status` – Exact status (`NEW`, `SCREENING`, `INTERVIEW`, `OFFERED`, `HIRED`, `REJECTED`)
- `minExperience` / `maxExperience` – Experience range in years
- `skill` – Filter by a specific skill
- `page` (default `0`), `size` (default `20`, max `100`), `sortBy` (default `createdAt`), `sortDir` (`asc` / `desc`)

### Sample Requests (`curl`)

**Create a Candidate:**
```bash
curl -X POST http://localhost:8081/api/v1/candidates \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Priya",
    "lastName": "Reddy",
    "email": "priya.reddy@example.com",
    "phone": "+91 9876543210",
    "location": "Hyderabad",
    "experienceYears": 5,
    "skills": ["Java", "Spring Boot", "PostgreSQL"],
    "status": "INTERVIEW",
    "expectedSalary": 1800000
  }'
```

**Search & Filter Candidates:**
```bash
curl "http://localhost:8081/api/v1/candidates?location=Hyderabad&minExperience=3&skill=Java&page=0&size=10"
```

**Update a Candidate:**
```bash
curl -X PUT http://localhost:8081/api/v1/candidates/1 \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Priya",
    "lastName": "Reddy",
    "email": "priya.reddy@example.com",
    "location": "Hyderabad",
    "experienceYears": 5,
    "skills": ["Java", "Spring Boot", "AWS"],
    "status": "OFFERED",
    "expectedSalary": 2000000
  }'
```

**Delete a Candidate:**
```bash
curl -X DELETE http://localhost:8081/api/v1/candidates/1
```

## Documentation
- [Technical Design & Scalability Plan](DESIGN.md)
- [AI Usage Report](AI_USAGE.md)