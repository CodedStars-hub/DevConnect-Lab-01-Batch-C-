package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectMemberRole;

import java.time.LocalDateTime;

public class ProjectMemberResponse {

    private Long developerId;
    private String developerName;
    private String developerEmail;
    private ProjectMemberRole role;
    private LocalDateTime joinedAt;

    public ProjectMemberResponse() {}

    public ProjectMemberResponse(Long developerId, String developerName, String developerEmail,
                                 ProjectMemberRole role, LocalDateTime joinedAt) {
        this.developerId = developerId;
        this.developerName = developerName;
        this.developerEmail = developerEmail;
        this.role = role;
        this.joinedAt = joinedAt;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public String getDeveloperName() {
        return developerName;
    }

    public void setDeveloperName(String developerName) {
        this.developerName = developerName;
    }

    public String getDeveloperEmail() {
        return developerEmail;
    }

    public void setDeveloperEmail(String developerEmail) {
        this.developerEmail = developerEmail;
    }

    public ProjectMemberRole getRole() {
        return role;
    }

    public void setRole(ProjectMemberRole role) {
        this.role = role;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}
