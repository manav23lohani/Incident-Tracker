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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentMatchers;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for IncidentServiceImpl.
 * Tests business logic with mocked dependencies.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("IncidentService Tests")
class IncidentServiceImplTest {

    @Mock
    private IncidentRepository incidentRepository;

    @Mock
    private IncidentMapper incidentMapper;

    @InjectMocks
    private IncidentServiceImpl incidentService;

    private UUID testIncidentId;
    private Incident testIncident;
    private CreateIncidentRequest createRequest;

    @BeforeEach
    void setUp() {
        testIncidentId = UUID.randomUUID();
        
        testIncident = Incident.builder()
            .id(testIncidentId)
            .title("Database connection timeout")
            .service("payment-service")
            .severity(SeverityLevel.SEV1)
            .status(IncidentStatus.OPEN)
            .owner("Alice Johnson")
            .summary("Connection pool exhausted under load")
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();

        createRequest = CreateIncidentRequest.builder()
            .title("Database connection timeout")
            .service("payment-service")
            .severity(SeverityLevel.SEV1)
            .owner("Alice Johnson")
            .summary("Connection pool exhausted under load")
            .build();
    }

    @Test
    @DisplayName("Should create incident successfully")
    void testCreateIncident_Success() {
        // Arrange
        IncidentResponse expectedResponse = buildIncidentResponse();
        when(incidentMapper.createRequestToEntity(createRequest)).thenReturn(testIncident);
        when(incidentRepository.save(any(Incident.class))).thenReturn(testIncident);
        when(incidentMapper.entityToResponse(testIncident)).thenReturn(expectedResponse);

        // Act
        IncidentResponse result = incidentService.createIncident(createRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(testIncidentId);
        assertThat(result.getStatus()).isEqualTo(IncidentStatus.OPEN);
        verify(incidentRepository, times(1)).save(any(Incident.class));
    }

    @Test
    @DisplayName("Should retrieve incident by ID")
    void testGetIncidentById_Success() {
        // Arrange
        IncidentResponse expectedResponse = buildIncidentResponse();
        when(incidentRepository.findById(testIncidentId)).thenReturn(Optional.of(testIncident));
        when(incidentMapper.entityToResponse(testIncident)).thenReturn(expectedResponse);

        // Act
        IncidentResponse result = incidentService.getIncidentById(testIncidentId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(testIncidentId);
        verify(incidentRepository, times(1)).findById(testIncidentId);
    }

    @Test
    @DisplayName("Should throw exception when incident not found")
    void testGetIncidentById_NotFound() {
        // Arrange
        when(incidentRepository.findById(testIncidentId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> incidentService.getIncidentById(testIncidentId))
            .isInstanceOf(IncidentNotFoundException.class);
        
        verify(incidentRepository, times(1)).findById(testIncidentId);
    }

    @Test
    @DisplayName("Should update incident successfully")
    void testUpdateIncident_Success() {
        // Arrange
        UpdateIncidentRequest updateRequest = UpdateIncidentRequest.builder()
            .status(IncidentStatus.MITIGATED)
            .owner("Bob Smith")
            .summary("Temporary fix applied")
            .build();

        Incident updatedIncident = Incident.builder()
            .id(testIncidentId)
            .title("Test Incident")
            .service("test-service")
            .severity(SeverityLevel.SEV1)
            .status(IncidentStatus.MITIGATED)
            .owner("Bob Smith")
            .summary("Temporary fix applied")
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();

        IncidentResponse expectedResponse = buildIncidentResponse();
        
        when(incidentRepository.findById(testIncidentId)).thenReturn(Optional.of(testIncident));
        when(incidentRepository.save(any(Incident.class))).thenReturn(updatedIncident);
        when(incidentMapper.entityToResponse(updatedIncident)).thenReturn(expectedResponse);

        // Act
        IncidentResponse result = incidentService.updateIncident(testIncidentId, updateRequest);

        // Assert
        assertThat(result).isNotNull();
        verify(incidentRepository, times(1)).save(any(Incident.class));
    }

    @Test
    @DisplayName("Should throw exception when updating resolved incident")
    void testUpdateIncident_ResolvedIncident() {
        // Arrange
        Incident resolvedIncident = Incident.builder()
            .id(testIncidentId)
            .title("Test Incident")
            .service("test-service")
            .severity(SeverityLevel.SEV1)
            .status(IncidentStatus.RESOLVED)
            .owner("Alice Johnson")
            .summary("Incident resolved")
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();

        UpdateIncidentRequest updateRequest = UpdateIncidentRequest.builder()
            .status(IncidentStatus.OPEN)
            .build();

        when(incidentRepository.findById(testIncidentId)).thenReturn(Optional.of(resolvedIncident));

        // Act & Assert
        assertThatThrownBy(() -> incidentService.updateIncident(testIncidentId, updateRequest))
            .isInstanceOf(IncidentImmutableException.class);
        
        verify(incidentRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should retrieve paginated incidents")
    void testGetIncidents_WithPagination() {
        // Arrange
        List<Incident> incidents = List.of(testIncident);
        Page<Incident> page = new PageImpl<>(incidents, PageRequest.of(0, 20), 1);
        IncidentResponse response = buildIncidentResponse();

        when(incidentRepository.findAll(
            ArgumentMatchers.<org.springframework.data.jpa.domain.Specification<Incident>>any(), 
            ArgumentMatchers.any(org.springframework.data.domain.Pageable.class)
        )).thenReturn(page);
        when(incidentMapper.entityToResponse(testIncident)).thenReturn(response);

        // Act
        PaginatedResponse<IncidentResponse> result = incidentService.getIncidents(
            0, 20, "createdAt", "DESC", null, null, null, null, null
        );

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getPageNumber()).isEqualTo(0);
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.isFirst()).isTrue();
        assertThat(result.isLast()).isTrue();
    }

    private IncidentResponse buildIncidentResponse() {
        return IncidentResponse.builder()
            .id(testIncidentId)
            .title("Database connection timeout")
            .service("payment-service")
            .severity(SeverityLevel.SEV1)
            .status(IncidentStatus.OPEN)
            .owner("Alice Johnson")
            .summary("Connection pool exhausted under load")
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
    }
}
