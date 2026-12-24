package com.prepdeploy.dto.associate;

import com.prepdeploy.entity.EmploymentStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Request DTO for creating an associate profile.
 */
public class AssociateProfileRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    private Long selectedAccountId;

    @NotBlank(message = "Full name is required")
    @Size(max = 150, message = "Full name must not exceed 150 characters")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    private String email;

    @Size(max = 30, message = "Phone number must not exceed 30 characters")
    @Pattern(
        regexp = "^$|^[0-9+()\\-\\s]{7,30}$",
        message = "Phone number contains invalid characters"
    )
    private String phone;

    @Size(max = 120, message = "Location must not exceed 120 characters")
    private String location;

    @Size(max = 120, message = "Designation must not exceed 120 characters")
    private String designation;

    @Size(max = 120, message = "Department must not exceed 120 characters")
    private String department;

    @Size(max = 200, message = "Education must not exceed 200 characters")
    private String education;

    @DecimalMin(value = "0.0", message = "Experience years cannot be negative")
    @DecimalMax(value = "60.0", message = "Experience years must not exceed 60")
    private BigDecimal experienceYears = BigDecimal.ZERO;

    private EmploymentStatus employmentStatus = EmploymentStatus.ACTIVE;

    public AssociateProfileRequest() {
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
}
