package com.prepdeploy.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA entity representing an associate's personal, professional, and target
 * client account information.
 *
 * <p>Stores raw foreign-key IDs ({@code userId}, {@code selectedAccountId}) to
 * avoid tight compile coupling and entity duplication with the Auth and Member 1
 * (Client Account) modules while feature branches are developed independently.
 * PostgreSQL enforces referential integrity via foreign-key constraints in
 * {@code database/member2_associate_profile.sql}.</p>
 */
@Entity
@Table(name = "associate_profile")
public class AssociateProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "selected_account_id")
    private Long selectedAccountId;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "phone", length = 30)
    private String phone;

    @Column(name = "location", length = 120)
    private String location;

    @Column(name = "designation", length = 120)
    private String designation;

    @Column(name = "department", length = 120)
    private String department;

    @Column(name = "education", length = 200)
    private String education;

    @Column(name = "experience_years", nullable = false, precision = 4, scale = 1)
    private BigDecimal experienceYears = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_status", nullable = false, length = 30)
    private EmploymentStatus employmentStatus = EmploymentStatus.ACTIVE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "associateProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AssociateSkill> skills = new ArrayList<>();

    public AssociateProfile() {
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
        normalizeFields();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
        normalizeFields();
    }

    private void normalizeFields() {
        if (this.fullName != null) {
            this.fullName = this.fullName.trim();
        }
        if (this.email != null) {
            this.email = this.email.trim().toLowerCase();
        }
        if (this.experienceYears == null) {
            this.experienceYears = BigDecimal.ZERO;
        }
        if (this.employmentStatus == null) {
            this.employmentStatus = EmploymentStatus.ACTIVE;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getSelectedAccountId() {
        return selectedAccountId;
    }

    public void setSelectedAccountId(Long selectedAccountId) {
        this.selectedAccountId = selectedAccountId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public BigDecimal getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(BigDecimal experienceYears) {
        this.experienceYears = experienceYears;
    }

    public EmploymentStatus getEmploymentStatus() {
        return employmentStatus;
    }

    public void setEmploymentStatus(EmploymentStatus employmentStatus) {
        this.employmentStatus = employmentStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<AssociateSkill> getSkills() {
        return skills;
    }

    public void setSkills(List<AssociateSkill> skills) {
        this.skills = skills;
    }

    public void addSkill(AssociateSkill skill) {
        skills.add(skill);
        skill.setAssociateProfile(this);
    }

    public void removeSkill(AssociateSkill skill) {
        skills.remove(skill);
        skill.setAssociateProfile(null);
    }
}
