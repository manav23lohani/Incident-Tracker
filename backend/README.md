# Incident Tracker Backend

A Spring Boot REST API for managing production incidents with pagination, filtering, and sorting.

## Quick Start

**Prerequisites:** Java 17+, Maven 3.8+, PostgreSQL 12+ (server running)

**1. Setup Database**
```bash
# Ensure PostgreSQL server is running, then:
createdb incident_tracker
```

**2. Start Application**
```bash
cd backend
mvn spring-boot:run
```

**3. Test API**
```bash
curl http://localhost:8080/api/incidents
```

## API overview

### Create Incident
**POST** `/api/incidents`
```bash
curl -X POST http://localhost:8080/api/incidents \
  -H "Content-Type: application/json" \
  -d '{"title":"DB timeout","service":"payment-service","severity":"SEV1","owner":"Alice","summary":"Pool exhausted"}'
```

### Get Incident
**GET** `/api/incidents/{id}`
```bash
curl http://localhost:8080/api/incidents/550e8400-e29b-41d4-a716-446655440000
```

### List Incidents
**GET** `/api/incidents?pageNumber=0&pageSize=20&sortBy=createdAt&sortDirection=DESC`

**Query Parameters:**
- `pageNumber`, `pageSize` (pagination)
- `sortBy`, `sortDirection` (sorting)
- `service`, `severity` (SEV1-4), `status` (OPEN/MITIGATED/RESOLVED), `owner` (filtering)

```bash
curl "http://localhost:8080/api/incidents?severity=SEV1&status=OPEN&pageSize=25"
```

### Update Incident
**PATCH** `/api/incidents/{id}`
```bash
curl -X PATCH http://localhost:8080/api/incidents/{id} \
  -H "Content-Type: application/json" \
  -d '{"status":"MITIGATED","owner":"Bob"}'
```

**Note:** Resolved incidents cannot be modified (409 Conflict).

## Testing

**Run all tests:**
```bash
mvn test
```

**Run specific test class:**
```bash
mvn test -Dtest=IncidentControllerTest
```

**Run specific test method:**
```bash
mvn test -Dtest=IncidentControllerTest#testCreateIncident
```

## Design Decisions

1. **3-Layer Architecture** (Controller → Service → Repository)
   - Clean separation of concerns
   - Testable and maintainable

2. **Server-side Pagination** (0-indexed)
   - Prevents large resultsets
   - Consistent with Spring Data conventions

3. **Composite Indexes** (status+createdAt, service+status)
   - Optimized for common filter/sort patterns
   - Only 5 essential indexes (tradeoff: fewer indexes, faster writes)

4. **Global Exception Handler**
   - Consistent error responses
   - Centralized error logic

5. **Immutable Resolved Incidents** (409 on update)
   - Prevents accidental modifications
   - Audit trail preservation

## Tech Stack

Java 17 | Spring Boot 3.2 | PostgreSQL | MapStruct | Flyway | JUnit 5
