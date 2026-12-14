package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              ProjectMapper projectMapper,
                              SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectResponse> getProjectById(Long projectId) {
        return projectRepository.findById(projectId)
                .map(projectMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return projectRepository.findBySkill(skill.trim()).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found: " + developerId);
        }
        return projectRepository.findProjectsByDeveloperId(developerId).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        if (isBlank(request.getProjectTitle()) || isBlank(request.getProjectDescription())
                || request.getOwnerId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "projectTitle, projectDescription, and ownerId are required");
        }

        Developer owner = resolveDeveloper(request.getOwnerId(), "Owner");
        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerId(
                request.getProjectTitle().trim(), owner.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Developer already owns a project with this title");
        }

        List<Skill> techStack = skillResolver.resolveSkills(request.getTechStack());
        List<ProjectMember> members = resolveMembers(request.getMembers());
        Project project = projectMapper.toEntity(request, owner, techStack, members);
        Project saved = projectRepository.save(project);
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public Optional<ProjectResponse> replaceProject(Long projectId, UpdateProjectRequest request) {
        Optional<Project> existingOpt = projectRepository.findById(projectId);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }

        if (isBlank(request.getProjectTitle()) || isBlank(request.getProjectDescription())
                || request.getOwnerId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "projectTitle, projectDescription, and ownerId are required for full update");
        }

        Developer owner = resolveDeveloper(request.getOwnerId(), "Owner");
        Project existing = existingOpt.get();

        boolean titleOrOwnerChanged = !existing.getProjectTitle().equalsIgnoreCase(request.getProjectTitle().trim())
                || !existing.getProjectOwner().getId().equals(owner.getId());
        if (titleOrOwnerChanged && projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerId(
                request.getProjectTitle().trim(), owner.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Developer already owns a project with this title");
        }

        List<Skill> techStack = skillResolver.resolveSkills(request.getTechStack());
        List<ProjectMember> members = resolveMembers(request.getMembers());
        projectMapper.applyFullUpdate(existing, request, owner, techStack, members);
        Project saved = projectRepository.save(existing);
        return Optional.of(projectMapper.toResponse(saved));
    }

    @Override
    @Transactional
    public Optional<ProjectResponse> updateProject(Long projectId, PatchProjectRequest request) {
        Optional<Project> existingOpt = projectRepository.findById(projectId);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }

        Project existing = existingOpt.get();
        Developer newOwner = request.getOwnerId() == null
                ? null
                : resolveDeveloper(request.getOwnerId(), "Owner");

        String effectiveTitle = request.getProjectTitle() != null
                ? request.getProjectTitle().trim()
                : existing.getProjectTitle();
        Long effectiveOwnerId = newOwner != null ? newOwner.getId() : existing.getProjectOwner().getId();

        boolean titleOrOwnerChanged = !existing.getProjectTitle().equalsIgnoreCase(effectiveTitle)
                || !existing.getProjectOwner().getId().equals(effectiveOwnerId);
        if (titleOrOwnerChanged && projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerId(
                effectiveTitle, effectiveOwnerId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Developer already owns a project with this title");
        }

        List<Skill> techStack = request.getTechStack() == null
                ? null
                : skillResolver.resolveSkills(request.getTechStack());
        List<ProjectMember> members = request.getMembers() == null
                ? null
                : resolveMembers(request.getMembers());

        projectMapper.applyPartialUpdate(existing, request, newOwner, techStack, members);
        Project saved = projectRepository.save(existing);
        return Optional.of(projectMapper.toResponse(saved));
    }

    private Developer resolveDeveloper(Long developerId, String label) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, label + " developer not found: " + developerId));
    }

    private List<ProjectMember> resolveMembers(List<ProjectMemberRequest> memberRequests) {
        if (memberRequests == null) {
            return new ArrayList<>();
        }
        // Deduplicate by developerId to respect the (developer_id, project_id) unique constraint
        Map<Long, ProjectMemberRequest> uniqueByDeveloper = new LinkedHashMap<>();
        for (ProjectMemberRequest req : memberRequests) {
            if (req.getDeveloperId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Member developerId is required");
            }
            uniqueByDeveloper.put(req.getDeveloperId(), req);
        }

        List<ProjectMember> members = new ArrayList<>();
        for (ProjectMemberRequest req : uniqueByDeveloper.values()) {
            Developer dev = resolveDeveloper(req.getDeveloperId(), "Member");
            ProjectMember member = new ProjectMember();
            member.setDeveloper(dev);
            member.setRole(req.getRole() != null ? req.getRole() : ProjectMemberRole.MEMBER);
            members.add(member);
        }
        return members;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
