package com.prepdeploy.entity;

/**
 * Employment status values permitted for an associate profile.
 * Matches the CHECK constraint on associate_profile.employment_status.
 */
public enum EmploymentStatus {
    ACTIVE,
    BENCH,
    IN_TRAINING,
    DEPLOYED,
    INACTIVE
}
