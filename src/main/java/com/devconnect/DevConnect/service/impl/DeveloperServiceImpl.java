package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final DeveloperMapper developerMapper;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                DeveloperMapper developerMapper,
                                SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.developerMapper = developerMapper;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloperResponse> getDeveloperById(Long id) {
        return developerRepository.findById(id)
                .map(developerMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return developerRepository.getDeveloperBySkill(skill.trim()).stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        if (isBlank(request.getName()) || isBlank(request.getEmail())
                || isBlank(request.getPhoneNumber()) || isBlank(request.getBio())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "name, email, phoneNumber, and bio are required");
        }

        if (developerRepository.findByEmail(request.getEmail()).isPresent()
                || developerRepository.findByPhoneNumber(request.getPhoneNumber()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Developer with this email or phoneNumber already exists");
        }

        List<Skill> skills = skillResolver.resolveSkills(request.getSkills());
        Developer developer = developerMapper.toEntity(request, skills);
        Developer saved = developerRepository.save(developer);
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public Optional<DeveloperResponse> replaceDeveloper(Long id, UpdateDeveloperRequest request) {
        Optional<Developer> existingOpt = developerRepository.findById(id);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }

        if (isBlank(request.getName()) || isBlank(request.getEmail())
                || isBlank(request.getPhoneNumber()) || isBlank(request.getBio())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "name, email, phoneNumber, and bio are required for full update");
        }

        checkDuplicateEmailOrPhone(id, request.getEmail(), request.getPhoneNumber());

        Developer existing = existingOpt.get();
        List<Skill> skills = skillResolver.resolveSkills(request.getSkills());
        developerMapper.applyFullUpdate(existing, request, skills);
        Developer saved = developerRepository.save(existing);
        return Optional.of(developerMapper.toResponse(saved));
    }

    @Override
    @Transactional
    public Optional<DeveloperResponse> updateDeveloper(Long id, PatchDeveloperRequest request) {
        Optional<Developer> existingOpt = developerRepository.findById(id);
        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }

        checkDuplicateEmailOrPhone(id, request.getEmail(), request.getPhoneNumber());

        Developer existing = existingOpt.get();
        List<Skill> skills = request.getSkills() == null
                ? null
                : skillResolver.resolveSkills(request.getSkills());
        developerMapper.applyPartialUpdate(existing, request, skills);
        Developer saved = developerRepository.save(existing);
        return Optional.of(developerMapper.toResponse(saved));
    }

    private void checkDuplicateEmailOrPhone(Long currentId, String email, String phoneNumber) {
        if (email != null) {
            developerRepository.findByEmail(email)
                    .filter(other -> !other.getId().equals(currentId))
                    .ifPresent(other -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already in use");
                    });
        }
        if (phoneNumber != null) {
            developerRepository.findByPhoneNumber(phoneNumber)
                    .filter(other -> !other.getId().equals(currentId))
                    .ifPresent(other -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number is already in use");
                    });
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
