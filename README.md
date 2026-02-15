# Incident Tracker – Full Stack README

A production-ready Incident Management system built with:

* **Backend:** Java 17, Spring Boot 3.2, PostgreSQL
* **Frontend:** React 18, TypeScript, Vite, Tailwind CSS

The system allows teams to create, track, filter, sort, and manage production incidents with pagination and filtering capabilities.

---

# 1. Setup / Run Instructions

## Prerequisites

* Java 17+
* Maven 3.8+
* Node.js 18+
* PostgreSQL 12+ (running locally)

---

## Backend Setup

### 1️. Create Database

Ensure PostgreSQL is running, then:

```bash
createdb incident_tracker
```

### 2️. Run Backend

```bash
cd backend
mvn spring-boot:run
```

Backend runs at:

```
http://localhost:8080
```

### 3️. Verify Backend

```bash
curl http://localhost:8080/api/incidents
```

---

## Frontend Setup

### 1️. Install Dependencies

```bash
cd frontend
npm install
```

### 2️. Run Development Server

```bash
npm run dev
```

Frontend runs at:

```
http://localhost:5173
```

Ensure the backend is running before using the frontend.

---

# 2. API Overview

Base URL:

```
http://localhost:8080/api/incidents
```

---

## Create Incident

**POST** `/api/incidents`

```bash
curl -X POST http://localhost:8080/api/incidents \
  -H "Content-Type: application/json" \
  -d '{"title":"DB timeout","service":"payment-service","severity":"SEV1","owner":"Alice","summary":"Pool exhausted"}'
```

---

## Get Incident by ID

**GET** `/api/incidents/{id}`

```bash
curl http://localhost:8080/api/incidents/{id}
```

---

## List Incidents (Pagination, Sorting, Filtering)

**GET** `/api/incidents`

Example:

```bash
curl "http://localhost:8080/api/incidents?severity=SEV1&status=OPEN&pageSize=25"
```

### Query Parameters

| Parameter       | Description                 |
| --------------- | --------------------------- |
| `pageNumber`    | 0-indexed page number       |
| `pageSize`      | Number of records per page  |
| `sortBy`        | Field to sort by            |
| `sortDirection` | ASC or DESC                 |
| `service`       | Filter by service name      |
| `severity`      | SEV1-4                      |
| `status`        | OPEN / MITIGATED / RESOLVED |
| `owner`         | Filter by owner             |

---

## Update Incident

**PATCH** `/api/incidents/{id}`

```bash
curl -X PATCH http://localhost:8080/api/incidents/{id} \
  -H "Content-Type: application/json" \
  -d '{"status":"MITIGATED","owner":"Bob"}'
```

**Resolved incidents cannot be modified** (returns 409 Conflict).

---

# 3. Design Decisions & Tradeoffs

## Backend

### 1️. 3-Layer Architecture (Controller → Service → Repository)

**Why:**

* Clean separation of concerns
* Business logic isolated in service layer
* Easy to unit test

**Tradeoff:**
Slightly more boilerplate but significantly improves maintainability.

---

### 2️. Server-Side Pagination (0-indexed)

**Why:**

* Prevents large result sets
* Reduces memory usage
* Aligns with Spring Data conventions

**Tradeoff:**
Requires consistent coordination with frontend pagination logic.

---

### 3️. Composite Indexing Strategy

Indexes:

* `(status, createdAt)`
* `(service, status)`

**Why:**

* Optimized for common filtering and sorting combinations
* Improved read performance

**Tradeoff:**
Limited number of indexes to maintain faster writes.

---

### 4️. Global Exception Handling

**Why:**

* Consistent API error format
* Centralized error logic
* Cleaner controllers

---

### 5️. Immutable Resolved Incidents

**Why:**

* Prevent accidental changes
* Preserve audit integrity

**Tradeoff:**
Requires explicit design decision if reopening incidents is later required.

---

## Frontend

### 1️. Server-Driven Sorting & Filtering

**Why:**

* Scales to large datasets
* Keeps frontend lightweight
* Avoids loading unnecessary data

**Tradeoff:**
More API calls on user interaction.

---

### 2️. Debounced Search (500ms)

**Why:**

* Prevents excessive API calls
* Improves performance
* Better user experience

**Tradeoff:**
Slight delay before results update.

---

### 3️. Component-Based Architecture (React + TypeScript)

**Why:**

* Reusable components
* Type safety
* Easier maintenance

---

### 4️. Tailwind CSS for Styling

**Why:**

* Rapid UI development
* Utility-first design
* Consistent styling

**Tradeoff:**
Utility-heavy markup can appear verbose.

---

# 4. Improvements With More Time

## Backend Improvements

###  Add Authentication & Authorization

* JWT-based authentication
* Role-based access control (RBAC)

###  Add Audit Logging

* Track who modified incidents
* Store modification history

###  Add Soft Delete

* Preserve historical records
* Allow recovery

###  Improve Test Coverage

* Add integration tests
* Add test containers for PostgreSQL

###  API Documentation

* Integrate Swagger / OpenAPI UI

###  Caching

* Add Redis caching for frequently queried filters

---

## Frontend Improvements

###  Error Boundary Handling

* Graceful failure UI

###  State Management

* Introduce React Query / Zustand for better data caching and synchronization

###  Dark Mode Support

* Improved accessibility and UX

###  E2E Testing

* Add Cypress or Playwright tests

---

# Tech Stack

## Backend

* Java 17
* Spring Boot 3.2
* PostgreSQL
* MapStruct
* Flyway
* JUnit 5

## Frontend

* React 18
* TypeScript
* Vite
* Tailwind CSS
