package com.incidenttracker.application.exception;

import java.util.UUID;

// Exception thrown when an incident is not found.
public class IncidentNotFoundException extends IncidentTrackerException {

    public IncidentNotFoundException(UUID id) {
        super("Incident not found with id: " + id);
    }

    public IncidentNotFoundException(String message) {
        super(message);
    }
}
