package com.incidenttracker.application.service;

import com.incidenttracker.application.dto.CreateIncidentRequest;
import com.incidenttracker.application.dto.IncidentResponse;
import com.incidenttracker.application.dto.PaginatedResponse;
import com.incidenttracker.application.dto.UpdateIncidentRequest;
import com.incidenttracker.domain.enums.IncidentStatus;
import com.incidenttracker.domain.enums.SeverityLevel;

import java.util.UUID;

public interface IncidentService {

    /**
     * Create a new incident.
     *
     * @param request the incident creation request
     * @return the created incident response
     */
    IncidentResponse createIncident(CreateIncidentRequest request);

    /**
     * Retrieve a single incident by ID.
     *
     * @param id the incident UUID
     * @return the incident response
     * @throws com.incidenttracker.application.exception.IncidentNotFoundException if not found
     */
    IncidentResponse getIncidentById(UUID id);

    /**
     * Retrieve incidents with pagination, filtering, and sorting.
     *
     * @param pageNumber zero-indexed page number
     * @param pageSize number of records per page
     * @param sortBy field to sort by
     * @param sortDirection sort direction (ASC/DESC)
     * @param title filter by title
     * @param service filter by service
     * @param severity filter by severity
     * @param status filter by status
     * @param owner filter by owner
     * @return paginated response
     */
    PaginatedResponse<IncidentResponse> getIncidents(
        int pageNumber,
        int pageSize,
        String sortBy,
        String sortDirection,
        String title,
        String service,
        SeverityLevel severity,
        IncidentStatus status,
        String owner
    );

    /**
     * Update an existing incident.
     *
     * @param id the incident UUID
     * @param request the update request
     * @return the updated incident response
     * @throws com.incidenttracker.application.exception.IncidentNotFoundException if not found
     * @throws com.incidenttracker.application.exception.IncidentImmutableException if incident cannot be updated
     */
    IncidentResponse updateIncident(UUID id, UpdateIncidentRequest request);
}
