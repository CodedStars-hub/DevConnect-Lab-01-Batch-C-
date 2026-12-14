package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DeveloperMapper {

    public Developer toEntity(CreateDeveloperRequest request, List<Skill> resolvedSkills) {
        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setEmail(request.getEmail());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setSkills(resolvedSkills);
        return developer;
    }

    public void applyFullUpdate(Developer developer, UpdateDeveloperRequest request, List<Skill> resolvedSkills) {
        developer.setName(request.getName());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setEmail(request.getEmail());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setSkills(resolvedSkills);
    }

    public void applyPartialUpdate(Developer developer, PatchDeveloperRequest request, List<Skill> resolvedSkills) {
        if (request.getName() != null) {
            developer.setName(request.getName());
        }
        if (request.getPhoneNumber() != null) {
            developer.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getEmail() != null) {
            developer.setEmail(request.getEmail());
        }
        if (request.getBio() != null) {
            developer.setBio(request.getBio());
        }
        if (request.getCity() != null) {
            developer.setCity(request.getCity());
        }
        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getGithubUrl() != null) {
            developer.setGithubInURL(request.getGithubUrl());
        }
        if (request.getLinkedInUrl() != null) {
            developer.setLinkedInURL(request.getLinkedInUrl());
        }
        if (resolvedSkills != null) {
            developer.setSkills(resolvedSkills);
        }
    }

    public DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setEmail(developer.getEmail());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGithubInURL());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());

        List<String> skillNames = developer.getSkills() == null
                ? List.of()
                : developer.getSkills().stream()
                .map(Skill::getName)
                .toList();
        response.setSkills(skillNames);

        List<Long> ownedProjectIds = developer.getOwnedProjects() == null
                ? List.of()
                : developer.getOwnedProjects().stream()
                .map(Project::getProjectId)
                .toList();
        response.setOwnedProjectIds(ownedProjectIds);

        return response;
    }

    public DeveloperSummaryResponse toSummary(Developer developer) {
        if (developer == null) {
            return null;
        }
        return new DeveloperSummaryResponse(developer.getId(), developer.getName(), developer.getEmail());
    }
}
