package com.prepdeploy.dto;

import jakarta.validation.constraints.NotNull;

public class QuestionStatusUpdateRequestDto {

    @NotNull(message = "Active status is required")
    private Boolean active;

    public QuestionStatusUpdateRequestDto() {
    }

    public QuestionStatusUpdateRequestDto(Boolean active) {
        this.active = active;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
