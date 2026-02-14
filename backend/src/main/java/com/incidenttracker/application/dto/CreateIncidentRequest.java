package com.incidenttracker.application.dto;

import com.incidenttracker.domain.enums.SeverityLevel;
import jakarta.validation.constraints.*;
import lombok.*;

/**
 * DTO for creating a new incident. Includes validation annotations to ensure that incoming data is valid.
 * The ValidationGroups interface allows for different validation rules when creating vs updating incidents.
**/

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateIncidentRequest {

    @NotBlank(message = "Title is required and cannot be blank")
    @Size(min = 3, max = 255, message = "Title must be between 3 and 255 characters")
    @Pattern(regexp = "^[^<>]*$", message = "Title contains invalid characters")
    private String title;

    @NotBlank(message = "Service is required and cannot be blank")
    @Size(min = 2, max = 100, message = "Service must be between 2 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z0-9\\s\\-_.]*$", message = "Service contains invalid characters")
    private String service;

    @NotNull(message = "Severity is required")
    private SeverityLevel severity;

    @Size(max = 100, message = "Owner must not exceed 100 characters")
    @Pattern(regexp = "^[a-zA-Z0-9\\s\\-_.@]*$", message = "Owner contains invalid characters", 
             groups = ValidationGroups.OnCreate.class)
    private String owner;

    @Size(max = 2000, message = "Summary must not exceed 2000 characters")
    private String summary;

    /**
     * Validation groups for different scenarios.
     */
    public interface ValidationGroups {
        interface OnCreate {}
        interface OnUpdate {}
    }
}
