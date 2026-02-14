package com.incidenttracker.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import com.incidenttracker.domain.enums.IncidentStatus;
import com.incidenttracker.domain.enums.SeverityLevel;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "incidents", indexes = {
    @Index(name = "idx_service", columnList = "service"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_severity", columnList = "severity"),
    @Index(name = "idx_created_at", columnList = "created_at"),
    @Index(name = "idx_owner", columnList = "owner"),
    @Index(name = "idx_status_created_at", columnList = "status, created_at"),
    @Index(name = "idx_severity_status", columnList = "severity, status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 100)
    private String service;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private SeverityLevel severity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private IncidentStatus status;

    @Column(length = 100)
    private String owner;

    @Column(length = 2000)
    private String summary;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public boolean canBeUpdated() {
        return !IncidentStatus.RESOLVED.equals(this.status);
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
