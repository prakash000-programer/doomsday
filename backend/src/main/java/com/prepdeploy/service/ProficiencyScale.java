package com.prepdeploy.service;

/**
 * Shared proficiency scale labels (1 to 5) for Member 2 services.
 */
public final class ProficiencyScale {

    private ProficiencyScale() {
    }

    public static String labelFor(int level) {
        return switch (level) {
            case 0 -> "Not Added";
            case 1 -> "Awareness";
            case 2 -> "Beginner";
            case 3 -> "Intermediate";
            case 4 -> "Advanced";
            case 5 -> "Expert";
            default -> throw new IllegalArgumentException(
                "Proficiency level must be between 1 and 5 (found: " + level + ")"
            );
        };
    }
}
