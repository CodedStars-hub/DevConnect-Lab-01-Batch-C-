package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectMemberResponse;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ProjectMapper {

    private final DeveloperMapper developerMapper;

    public ProjectMapper(DeveloperMapper developerMapper) {
        this.developerMapper = developerMapper;
    }

    public Project toEntity(CreateProjectRequest request, Developer owner,
                            List<Skill> techStack, List<ProjectMember> members) {
        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setSkills(request.getSkills() == null ? new ArrayList<>() : new ArrayList<>(request.getSkills()));
        project.setTechStack(techStack);
        project.setProjectOwner(owner);
        project.setGitHubUrl(request.getGitHubUrl());
        if (members != null) {
            members.forEach(m -> m.setProject(project));
            project.setMembers(members);
        }
        return project;
    }

    public void applyFullUpdate(Project project, UpdateProjectRequest request, Developer owner,
                                List<Skill> techStack, List<ProjectMember> members) {
        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setSkills(request.getSkills() == null ? new ArrayList<>() : new ArrayList<>(request.getSkills()));
        project.setTechStack(techStack);
        project.setProjectOwner(owner);
        project.setGitHubUrl(request.getGitHubUrl());
        syncMembers(project, members);
    }

    public void applyPartialUpdate(Project project, PatchProjectRequest request, Developer owner,
                                   List<Skill> techStack, List<ProjectMember> members) {
        if (request.getProjectTitle() != null) {
            project.setProjectTitle(request.getProjectTitle());
        }
        if (request.getProjectDescription() != null) {
            project.setProjectDescription(request.getProjectDescription());
        }
        if (request.getSkills() != null) {
            project.setSkills(new ArrayList<>(request.getSkills()));
        }
        if (techStack != null) {
            project.setTechStack(techStack);
        }
        if (owner != null) {
            project.setProjectOwner(owner);
        }
        if (request.getGitHubUrl() != null) {
            project.setGitHubUrl(request.getGitHubUrl());
        }
        if (members != null) {
            syncMembers(project, members);
        }
    }

    private void syncMembers(Project project, List<ProjectMember> desiredMembers) {
        if (desiredMembers == null) {
            project.getMembers().clear();
            return;
        }
        Map<Long, ProjectMember> existingByDevId = project.getMembers().stream()
                .collect(Collectors.toMap(m -> m.getDeveloper().getId(), Function.identity()));

        Map<Long, ProjectMember> desiredByDevId = desiredMembers.stream()
                .collect(Collectors.toMap(m -> m.getDeveloper().getId(), Function.identity()));

        // Remove members not in desired list
        project.getMembers().removeIf(m -> !desiredByDevId.containsKey(m.getDeveloper().getId()));

        // Update existing or add new
        for (ProjectMember desired : desiredMembers) {
            Long devId = desired.getDeveloper().getId();
            ProjectMember existing = existingByDevId.get(devId);
            if (existing != null) {
                existing.setRole(desired.getRole());
            } else {
                desired.setProject(project);
                project.getMembers().add(desired);
            }
        }
    }

    public ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setSkills(project.getSkills() == null ? List.of() : List.copyOf(project.getSkills()));
        response.setTechStack(project.getTechStack() == null
                ? List.of()
                : project.getTechStack().stream().map(Skill::getName).toList());
        response.setOwner(developerMapper.toSummary(project.getProjectOwner()));
        response.setGitHubUrl(project.getGitHubUrl());
        response.setProjectCreatedAt(project.getProjectCreatedAt());

        List<ProjectMemberResponse> memberResponses = project.getMembers() == null
                ? List.of()
                : project.getMembers().stream()
                .map(m -> new ProjectMemberResponse(
                        m.getDeveloper().getId(),
                        m.getDeveloper().getName(),
                        m.getDeveloper().getEmail(),
                        m.getRole(),
                        m.getJoinedAt()))
                .toList();
        response.setMembers(memberResponses);

        return response;
    }
}
