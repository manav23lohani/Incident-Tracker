package com.incidenttracker.presentation.controller;

import com.incidenttracker.application.dto.CreateIncidentRequest;
import com.incidenttracker.application.dto.IncidentQueryParams;
import com.incidenttracker.application.dto.IncidentResponse;
import com.incidenttracker.application.dto.PaginatedResponse;
import com.incidenttracker.application.dto.UpdateIncidentRequest;
import com.incidenttracker.application.service.IncidentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for incident management endpoints.
 * Handles HTTP requests and responses with automatic validation.
 
 * Validation Strategy:
 * - Uses Jakarta validation annotations (@Valid) for automatic validation
 * - Query parameters validated via IncidentQueryParams DTO
 * - Request body validated via CreateIncidentRequest and UpdateIncidentRequest DTOs
 * - Framework returns 400 Bad Request on invalid input
 */
@RestController
@RequestMapping("/api/incidents")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class IncidentController {

    private final IncidentService incidentService;

    /**
     * POST /api/incidents
     * Create a new incident.
     *
     * @param request the incident creation request
     * @return ResponseEntity with created incident (HTTP 201)
     */
    @PostMapping
    public ResponseEntity<IncidentResponse> createIncident(
        @Valid @RequestBody CreateIncidentRequest request
    ) {
        log.info("Received request to create incident: {}", request.getTitle());
        IncidentResponse response = incidentService.createIncident(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/incidents/:id
     * Retrieve a single incident by ID.
     *
     * @param id the incident UUID
     * @return ResponseEntity with incident details (HTTP 200)
     */
    @GetMapping("/{id}")
    public ResponseEntity<IncidentResponse> getIncident(@PathVariable UUID id) {
        log.info("Received request to get incident: {}", id);
        IncidentResponse response = incidentService.getIncidentById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/incidents
     * Retrieve paginated incidents with filtering and sorting.
     *
     * Query Parameters:
     * - pageNumber: zero-indexed page number (default: 0, min: 0)
     * - pageSize: number of records per page (default: 20, range: 1-100)
     * - sortBy: field to sort by (default: createdAt, allowed: id, title, service, severity, status, owner, createdAt, updatedAt)
     * - sortDirection: sort direction (default: DESC, allowed: ASC, DESC)
     * - title: filter by incident title (case-insensitive substring match)
     * - service: filter by service name (case-insensitive substring match)
     * - severity: filter by severity level (SEV1, SEV2, SEV3, SEV4)
     * - status: filter by status (OPEN, MITIGATED, RESOLVED)
     * - owner: filter by owner name (case-insensitive substring match)
     *
     * @param queryParams validated pagination and filter parameters
     * @return ResponseEntity with paginated incidents (HTTP 200)
     */
    @GetMapping
    public ResponseEntity<PaginatedResponse<IncidentResponse>> getIncidents(
        @Valid IncidentQueryParams queryParams
    ) {
        log.info("Received request to list incidents - page: {}, size: {}",
                 queryParams.getPageNumber(), queryParams.getPageSize());

        // Trim filter strings to remove extra whitespace
        String title = queryParams.getTitle() != null ? queryParams.getTitle().trim() : null;
        String service = queryParams.getService() != null ? queryParams.getService().trim() : null;
        String owner = queryParams.getOwner() != null ? queryParams.getOwner().trim() : null;

        PaginatedResponse<IncidentResponse> response = incidentService.getIncidents(
            queryParams.getPageNumber(),
            queryParams.getPageSize(),
            queryParams.getSortBy(),
            queryParams.getSortDirection(),
            title,
            service,
            queryParams.getSeverity(),
            queryParams.getStatus(),
            owner
        );

        return ResponseEntity.ok(response);
    }

    /**
     * PATCH /api/incidents/:id
     * Update an existing incident.
     * Allows partial updates of status, owner, and summary.
     *
     * @param id the incident UUID
     * @param request the update request
     * @return ResponseEntity with updated incident (HTTP 200)
     */
    @PatchMapping("/{id}")
    public ResponseEntity<IncidentResponse> updateIncident(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateIncidentRequest request
    ) {
        log.info("Received request to update incident: {}", id);
        IncidentResponse response = incidentService.updateIncident(id, request);
        return ResponseEntity.ok(response);
    }
}
