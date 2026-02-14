package com.incidenttracker.application.dto;

import com.incidenttracker.domain.enums.IncidentStatus;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateIncidentRequest {

    private IncidentStatus status;

    @Size(max = 100, message = "Owner must not exceed 100 characters")
    @Pattern(regexp = "^[a-zA-Z0-9\\s\\-_.@]*$", message = "Owner contains invalid characters")
    private String owner;

    @Size(max = 2000, message = "Summary must not exceed 2000 characters")
    private String summary;
}
