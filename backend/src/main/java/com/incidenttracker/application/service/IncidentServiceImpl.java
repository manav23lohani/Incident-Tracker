package com.incidenttracker.application.service;

import com.incidenttracker.application.dto.CreateIncidentRequest;
import com.incidenttracker.application.dto.IncidentResponse;
import com.incidenttracker.application.dto.PaginatedResponse;
import com.incidenttracker.application.dto.UpdateIncidentRequest;
import com.incidenttracker.application.exception.IncidentImmutableException;
import com.incidenttracker.application.exception.IncidentNotFoundException;
import com.incidenttracker.application.mapper.IncidentMapper;
import com.incidenttracker.domain.entity.Incident;
import com.incidenttracker.domain.enums.IncidentStatus;
import com.incidenttracker.domain.enums.SeverityLevel;
import com.incidenttracker.persistence.IncidentRepository;
import com.incidenttracker.persistence.IncidentSpecification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class IncidentServiceImpl implements IncidentService {

    private final IncidentRepository incidentRepository;
    private final IncidentMapper incidentMapper;

    @Override
    @Transactional
    public IncidentResponse createIncident(CreateIncidentRequest request) {
        log.info("Creating new incident with title: {}", request.getTitle());

        Incident incident = incidentMapper.createRequestToEntity(request);
        incident.setStatus(IncidentStatus.OPEN); // Default status
        
        Incident savedIncident = incidentRepository.save(incident);
        log.info("Incident created successfully with id: {}", savedIncident.getId());

        return incidentMapper.entityToResponse(savedIncident);
    }

    @Override
    public IncidentResponse getIncidentById(UUID id) {
        log.debug("Fetching incident with id: {}", id);

        Incident incident = incidentRepository.findById(id)
            .orElseThrow(() -> new IncidentNotFoundException(id));

        return incidentMapper.entityToResponse(incident);
    }

    @Override
    public PaginatedResponse<IncidentResponse> getIncidents(
        int pageNumber,
        int pageSize,
        String sortBy,
        String sortDirection,
        String title,
        String service,
        SeverityLevel severity,
        IncidentStatus status,
        String owner
    ) {
        log.debug("Fetching incidents with filters - page: {}, size: {}, sort: {}",
                 pageNumber, pageSize, sortBy);

        // Build Sort object from pre-validated parameters
        Sort.Direction direction = "DESC".equalsIgnoreCase(sortDirection)
            ? Sort.Direction.DESC
            : Sort.Direction.ASC;
        Sort sort = Sort.by(direction, sortBy);

        // Create Pageable with validated parameters
        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);

        // Build dynamic specification using ORM Criteria API
        var specification = IncidentSpecification.withFilters(title, service, severity, status, owner);

        // Fetch paginated results using specification
        Page<Incident> incidentPage = incidentRepository.findAll(specification, pageable);

        // Convert to DTOs
        var content = incidentPage.getContent()
            .stream()
            .map(incidentMapper::entityToResponse)
            .toList();

        return PaginatedResponse.<IncidentResponse>builder()
            .content(content)
            .pageNumber(incidentPage.getNumber())
            .pageSize(incidentPage.getSize())
            .totalElements(incidentPage.getTotalElements())
            .totalPages(incidentPage.getTotalPages())
            .hasMore(incidentPage.hasNext())
            .isFirst(incidentPage.isFirst())
            .isLast(incidentPage.isLast())
            .build();
    }

    @Override
    @Transactional
    public IncidentResponse updateIncident(UUID id, UpdateIncidentRequest request) {
        log.info("Updating incident with id: {}", id);

        Incident incident = incidentRepository.findById(id)
            .orElseThrow(() -> new IncidentNotFoundException(id));

        // Check if incident can be updated
        if (!incident.canBeUpdated()) {
            throw new IncidentImmutableException(id, "Resolved incidents cannot be modified");
        }

        // Use mapper to apply updates (handles null-value strategy automatically)
        incidentMapper.updateEntityFromRequest(request, incident);

        Incident updatedIncident = incidentRepository.save(incident);
        log.info("Incident updated successfully with id: {}", updatedIncident.getId());

        return incidentMapper.entityToResponse(updatedIncident);
    }
}
