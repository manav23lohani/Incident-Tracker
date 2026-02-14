package com.incidenttracker.persistence;

import com.incidenttracker.domain.entity.Incident;
import com.incidenttracker.domain.enums.IncidentStatus;
import com.incidenttracker.domain.enums.SeverityLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository interface for Incident entity.
 * Follows Repository Pattern for data access abstraction.
 * Uses JpaSpecificationExecutor for flexible, type-safe ORM queries.
 */
@Repository
public interface IncidentRepository extends JpaRepository<Incident, UUID>, JpaSpecificationExecutor<Incident> {

    Page<Incident> findByServiceContainingIgnoreCase(String service, Pageable pageable);

    Page<Incident> findByStatus(IncidentStatus status, Pageable pageable);

    Page<Incident> findBySeverity(SeverityLevel severity, Pageable pageable);
}
