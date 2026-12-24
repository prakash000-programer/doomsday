package com.prepdeploy.dto.associate;

import java.util.ArrayList;
import java.util.List;

/**
 * Aggregated skill gap analysis comparing an associate's existing skills
 * against a target client account's required skills.
 */
public class SkillAnalysisResponse {

    private Long associateId;
    private String associateName;
    private Long accountId;
    private String accountName;
    private int totalRequiredSkills;
    private int satisfiedSkillsCount;
    private int weakSkillsCount;
    private int missingSkillsCount;
    private int criticalGapsCount;
    private double skillCoveragePercentage;
    private List<SkillGapItemResponse> skills = new ArrayList<>();
    private List<AssociateSkillResponse> existingSkills = new ArrayList<>();
    private List<SkillGapItemResponse> missingSkills = new ArrayList<>();
    private List<SkillGapItemResponse> criticalSkillGaps = new ArrayList<>();

    public SkillAnalysisResponse() {
    }

    public Long getAssociateId() {
        return associateId;
    }

    public void setAssociateId(Long associateId) {
        this.associateId = associateId;
    }

    public String getAssociateName() {
        return associateName;
    }

    public void setAssociateName(String associateName) {
        this.associateName = associateName;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public int getTotalRequiredSkills() {
        return totalRequiredSkills;
    }

    public void setTotalRequiredSkills(int totalRequiredSkills) {
        this.totalRequiredSkills = totalRequiredSkills;
    }

    public int getSatisfiedSkillsCount() {
        return satisfiedSkillsCount;
    }

    public void setSatisfiedSkillsCount(int satisfiedSkillsCount) {
        this.satisfiedSkillsCount = satisfiedSkillsCount;
    }

    public int getWeakSkillsCount() {
        return weakSkillsCount;
    }

    public void setWeakSkillsCount(int weakSkillsCount) {
        this.weakSkillsCount = weakSkillsCount;
    }

    public int getMissingSkillsCount() {
        return missingSkillsCount;
    }

    public void setMissingSkillsCount(int missingSkillsCount) {
        this.missingSkillsCount = missingSkillsCount;
    }

    public int getCriticalGapsCount() {
        return criticalGapsCount;
    }

    public void setCriticalGapsCount(int criticalGapsCount) {
        this.criticalGapsCount = criticalGapsCount;
    }

    public double getSkillCoveragePercentage() {
        return skillCoveragePercentage;
    }

    public void setSkillCoveragePercentage(double skillCoveragePercentage) {
        this.skillCoveragePercentage = skillCoveragePercentage;
    }

    public List<SkillGapItemResponse> getSkills() {
        return skills;
    }

    public void setSkills(List<SkillGapItemResponse> skills) {
        this.skills = skills;
    }

    public List<AssociateSkillResponse> getExistingSkills() {
        return existingSkills;
    }

    public void setExistingSkills(List<AssociateSkillResponse> existingSkills) {
        this.existingSkills = existingSkills;
    }

    public List<SkillGapItemResponse> getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(List<SkillGapItemResponse> missingSkills) {
        this.missingSkills = missingSkills;
    }

    public List<SkillGapItemResponse> getCriticalSkillGaps() {
        return criticalSkillGaps;
    }

    public void setCriticalSkillGaps(List<SkillGapItemResponse> criticalSkillGaps) {
        this.criticalSkillGaps = criticalSkillGaps;
    }
}
