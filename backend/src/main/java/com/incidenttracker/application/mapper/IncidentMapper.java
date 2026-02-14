package com.incidenttracker.application.mapper;

import com.incidenttracker.application.dto.CreateIncidentRequest;
import com.incidenttracker.application.dto.IncidentResponse;
import com.incidenttracker.application.dto.UpdateIncidentRequest;
import com.incidenttracker.domain.entity.Incident;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

/**
 * Mapper interface for converting between Incident entity and DTOs.

 * Configuration:
 * - componentModel = SPRING: Generates Spring @Component bean
 * - unmappedTargetPolicy = IGNORE: Ignore fields that don't have mapping
 * - nullValuePropertyMappingStrategy = IGNORE: Don't map null values during updates
 */
@Mapper(
    componentModel = MappingConstants.ComponentModel.SPRING,
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface IncidentMapper {

    /**
     * Convert CreateIncidentRequest DTO to Incident entity.
     * Maps all request fields to corresponding entity fields.
     *
     * @param request the incident creation request
     * @return a new Incident entity (ready for persistence)
     */
    Incident createRequestToEntity(CreateIncidentRequest request);

    /**
     * Convert Incident entity to IncidentResponse DTO.
     * Includes all entity fields for the API response.
     *
     * @param incident the incident entity from database
     * @return the incident response for HTTP response
     */
    IncidentResponse entityToResponse(Incident incident);

    /**
     * Update Incident entity with fields from UpdateIncidentRequest.
     * Uses null-value strategy to preserve existing fields not in request.
     * This is useful for PATCH operations (partial updates).
     *
     * @param request the update request with optional fields
     * @param incident the existing incident to update (modified in-place)
     */
    void updateEntityFromRequest(UpdateIncidentRequest request, @MappingTarget Incident incident);
}
