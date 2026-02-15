package com.incidenttracker.application.dto;

import com.incidenttracker.domain.enums.IncidentStatus;
import com.incidenttracker.domain.enums.SeverityLevel;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Builder.Default;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for incident query parameters, including pagination, sorting, and filtering.
 * Validation annotations ensure that incoming parameters are within expected ranges and formats.
 * Default values are provided for pagination and sorting to simplify client requests.
**/

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncidentQueryParams {

    @Default
    @Min(value = 0, message = "Page number must be >= 0")
    private Integer pageNumber = 0;

    @Default
    @Min(value = 1, message = "Page size must be >= 1")
    @Max(value = 100, message = "Page size must be <= 100")
    private Integer pageSize = 20;

    @Default
    @Pattern(
        regexp = "^(id|title|service|severity|status|owner|createdAt|updatedAt)$",
        message = "Invalid sort field. Allowed: id, title, service, severity, status, owner, createdAt, updatedAt"
    )
    private String sortBy = "createdAt";

    @Default
    @Pattern(
        regexp = "^(ASC|DESC)$",
        message = "Sort direction must be ASC or DESC"
    )
    private String sortDirection = "DESC";

    // Filter parameters (optional, trimmed and validated by framework)
    private String title;

    private String service;

    private SeverityLevel severity;

    private IncidentStatus status;

    private String owner;

    /**
     * Post-process filter strings: trim whitespace and convert empty strings to null.
     */
    @Override
    public String toString() {
        return "IncidentQueryParams{" +
                "pageNumber=" + pageNumber +
                ", pageSize=" + pageSize +
                ", sortBy='" + sortBy + '\'' +
                ", sortDirection='" + sortDirection + '\'' +
                ", title='" + (title != null ? title.trim() : null) + '\'' +
                ", service='" + (service != null ? service.trim() : null) + '\'' +
                ", severity=" + severity +
                ", status=" + status +
                ", owner='" + (owner != null ? owner.trim() : null) + '\'' +
                '}';
    }
}
