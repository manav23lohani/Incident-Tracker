package com.incidenttracker.application.exception;

import java.util.UUID;

// Exception thrown when attempting to modify an incident that cannot be updated.
public class IncidentImmutableException extends IncidentTrackerException {

    public IncidentImmutableException(UUID id, String reason) {
        super("Incident " + id + " cannot be modified: " + reason);
    }

    public IncidentImmutableException(String message) {
        super(message);
    }
}
