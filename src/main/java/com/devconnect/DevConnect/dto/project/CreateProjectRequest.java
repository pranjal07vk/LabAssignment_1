package com.devconnect.DevConnect.dto.project;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public class CreateProjectRequest {

    @NotBlank(message = "Project title is required")
    @Size(max = 255, message = "Project title cannot exceed 255 characters")
    private String projectTitle;

    @NotBlank(message = "Project description is required")
    @Size(max = 255, message = "Project description cannot exceed 255 characters")
    private String projectDescription;

    private List<String> skills;

    @NotNull(message = "Project owner ID is required")
    @Positive(message = "Owner ID must be positive")
    private Long ownerId;

    private List<@Positive Long> techStackIds;

    @Valid
    private List<ProjectMemberRequest> members;

    @Size(max = 255, message = "GitHub URL cannot exceed 255 characters")
    private String gitHubUrl;

    public CreateProjectRequest() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<Long> getTechStackIds() {
        return techStackIds;
    }

    public void setTechStackIds(List<Long> techStackIds) {
        this.techStackIds = techStackIds;
    }

    public List<ProjectMemberRequest> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequest> members) {
        this.members = members;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }
}