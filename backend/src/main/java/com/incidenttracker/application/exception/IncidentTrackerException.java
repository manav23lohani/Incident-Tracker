package com.incidenttracker.application.exception;

//Base exception for the incident tracker application.
public class IncidentTrackerException extends RuntimeException {

    public IncidentTrackerException(String message) {
        super(message);
    }

    public IncidentTrackerException(String message, Throwable cause) {
        super(message, cause);
    }
}
