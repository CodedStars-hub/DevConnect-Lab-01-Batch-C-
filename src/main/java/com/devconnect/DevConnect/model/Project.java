package com.devconnect.DevConnect.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long projectId;

    @Column(name = "project_title",
            nullable = false)
    private String projectTitle;

    @Column(name = "project_description",
            nullable = false)
    private String projectDescription;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "project_skills",
            joinColumns = @JoinColumn(name = "projectId"))
    private List<String> skills = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private Developer projectOwner;

    @OneToMany(
            mappedBy = "project",
            fetch = FetchType.LAZY,
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<ProjectMember> members = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "project_tech_stack",
            joinColumns = @JoinColumn(name = "project_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private List<Skill> techStack = new ArrayList<>();


    @Column(name = "created_at", updatable = false)
    private LocalDateTime projectCreatedAt;

    @Column(name = "github_url")
    private String gitHubUrl;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "project_member_ids")
    private List<Long> memberIds = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.projectCreatedAt = LocalDateTime.now();
    }

    public Project() {}


    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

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

    public LocalDateTime getProjectCreatedAt() {
        return projectCreatedAt;
    }

    public void setProjectCreatedAt(LocalDateTime projectCreatedAt) {
        this.projectCreatedAt = projectCreatedAt;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
    }

    public Developer getProjectOwner() {
        return projectOwner;
    }

    public void setProjectOwner(Developer projectOwner) {
        this.projectOwner = projectOwner;
    }

    public List<ProjectMember> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMember> members) {
        this.members = members;
    }

    public List<Skill> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<Skill> techStack) {
        this.techStack = techStack;
    }
}
