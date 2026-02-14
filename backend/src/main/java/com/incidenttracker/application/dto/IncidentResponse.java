package com.incidenttracker.application.dto;

import com.incidenttracker.domain.enums.IncidentStatus;
import com.incidenttracker.domain.enums.SeverityLevel;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncidentResponse {
    private UUID id;
    private String title;
    private String service;
    private SeverityLevel severity;
    private IncidentStatus status;
    private String owner;
    private String summary;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
