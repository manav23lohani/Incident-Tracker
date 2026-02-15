package com.incidenttracker.persistence;

import com.incidenttracker.domain.entity.Incident;
import com.incidenttracker.domain.enums.IncidentStatus;
import com.incidenttracker.domain.enums.SeverityLevel;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specification class for building dynamic Incident queries using JPA Criteria API.
 * Provides reusable, type-safe query predicates.
 */
public class IncidentSpecification {

    /**
     * Specification for filtering by title (case-insensitive substring match).
     *
     * @param title the title to filter by (nullable)
     * @return Specification or null if title is null
     */
    public static Specification<Incident> hasTitle(String title) {
        return (root, query, criteriaBuilder) -> {
            if (title == null || title.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("title")),
                "%" + title.toLowerCase() + "%"
            );
        };
    }

    /**
     * Specification for filtering by service name (case-insensitive substring match).
     *
     * @param service the service name to filter by (nullable)
     * @return Specification or null if service is null
     */
    public static Specification<Incident> hasService(String service) {
        return (root, query, criteriaBuilder) -> {
            if (service == null || service.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("service")),
                "%" + service.toLowerCase() + "%"
            );
        };
    }

    /**
     * Specification for filtering by severity level.
     *
     * @param severity the severity level to filter by (nullable)
     * @return Specification or null if severity is null
     */
    public static Specification<Incident> hasSeverity(SeverityLevel severity) {
        return (root, query, criteriaBuilder) -> {
            if (severity == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("severity"), severity);
        };
    }

    /**
     * Specification for filtering by status.
     *
     * @param status the incident status to filter by (nullable)
     * @return Specification or null if status is null
     */
    public static Specification<Incident> hasStatus(IncidentStatus status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }

    /**
     * Specification for filtering by owner name (case-insensitive substring match).
     *
     * @param owner the owner name to filter by (nullable)
     * @return Specification or null if owner is null
     */
    public static Specification<Incident> hasOwner(String owner) {
        return (root, query, criteriaBuilder) -> {
            if (owner == null || owner.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("owner")),
                "%" + owner.toLowerCase() + "%"
            );
        };
    }

    /**
     * Combines multiple filter specifications using AND logic.
     *
     * @param title title filter
     * @param service service name filter
     * @param severity severity level filter
     * @param status incident status filter
     * @param owner owner name filter
     * @return combined Specification with all filters
     */
    public static Specification<Incident> withFilters(
        String title,
        String service,
        SeverityLevel severity,
        IncidentStatus status,
        String owner
    ) {
        return Specification
            .where(hasTitle(title))
            .and(hasService(service))
            .and(hasSeverity(severity))
            .and(hasStatus(status))
            .and(hasOwner(owner));
    }
}
