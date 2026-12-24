package com.prepdeploy.dto.associate;

/**
 * Per-skill comparison result produced by {@code SkillAnalysisService}.
 *
 * <p>Status values:
 * <ul>
 *   <li>{@code SATISFIED} - {@code gap <= 0}</li>
 *   <li>{@code WEAK} - associate has the skill, but {@code gap > 0}</li>
 *   <li>{@code MISSING} - associate does not have the skill ({@code currentLevel == 0})</li>
 * </ul>
 * </p>
 */
public class SkillGapItemResponse {

    private String skillName;
    private int requiredLevel;
    private String requiredLevelLabel;
    private int currentLevel;
    private String currentLevelLabel;
    private int gap;
    private boolean critical;
    private String status;
    private String recommendation;

    public SkillGapItemResponse() {
    }

    public SkillGapItemResponse(
        String skillName,
        int requiredLevel,
        String requiredLevelLabel,
        int currentLevel,
        String currentLevelLabel,
        int gap,
        boolean critical,
        String status,
        String recommendation
    ) {
        this.skillName = skillName;
        this.requiredLevel = requiredLevel;
        this.requiredLevelLabel = requiredLevelLabel;
        this.currentLevel = currentLevel;
        this.currentLevelLabel = currentLevelLabel;
        this.gap = gap;
        this.critical = critical;
        this.status = status;
        this.recommendation = recommendation;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public int getRequiredLevel() {
        return requiredLevel;
    }

    public void setRequiredLevel(int requiredLevel) {
        this.requiredLevel = requiredLevel;
    }

    public String getRequiredLevelLabel() {
        return requiredLevelLabel;
    }

    public void setRequiredLevelLabel(String requiredLevelLabel) {
        this.requiredLevelLabel = requiredLevelLabel;
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(int currentLevel) {
        this.currentLevel = currentLevel;
    }

    public String getCurrentLevelLabel() {
        return currentLevelLabel;
    }

    public void setCurrentLevelLabel(String currentLevelLabel) {
        this.currentLevelLabel = currentLevelLabel;
    }

    public int getGap() {
        return gap;
    }

    public void setGap(int gap) {
        this.gap = gap;
    }

    public boolean isCritical() {
        return critical;
    }

    public void setCritical(boolean critical) {
        this.critical = critical;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }
}
