package com.incidenttracker.domain.enums;

public enum SeverityLevel {
    SEV1("Critical", 1),
    SEV2("High", 2),
    SEV3("Medium", 3),
    SEV4("Low", 4);

    private final String displayName;
    private final int level;

    SeverityLevel(String displayName, int level) {
        this.displayName = displayName;
        this.level = level;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getLevel() {
        return level;
    }
}
