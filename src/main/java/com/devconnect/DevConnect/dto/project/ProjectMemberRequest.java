package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectMemberRole;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class ProjectMemberRequest {

    @NotNull(message = "Developer ID is required")
    @Positive(message = "Developer ID must be positive")
    private Long developerId;

    @NotNull(message = "Project member role is required")
    private ProjectMemberRole role;

    public ProjectMemberRequest() {}

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public ProjectMemberRole getRole() {
        return role;
    }

    public void setRole(ProjectMemberRole role) {
        this.role = role;
    }
}