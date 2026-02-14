package com.incidenttracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application entry point for the Incident Tracker Backend.
 * Initializes the Spring Boot application context.
 */
@SpringBootApplication
public class IncidentTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(IncidentTrackerApplication.class, args);
    }
}
