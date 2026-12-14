package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class SkillResolver {

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    /**
     * Resolves a list of skill names into persisted Skill entities, deduplicating
     * case-insensitively and creating missing Skill records when needed.
     */
    public List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null) {
            return new ArrayList<>();
        }
        Map<String, String> uniqueNames = new LinkedHashMap<>();
        for (String raw : skillNames) {
            if (raw != null && !raw.isBlank()) {
                String trimmed = raw.trim();
                uniqueNames.putIfAbsent(trimmed.toLowerCase(Locale.ROOT), trimmed);
            }
        }
        List<Skill> resolved = new ArrayList<>();
        for (String name : uniqueNames.values()) {
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name)));
            resolved.add(skill);
        }
        return resolved;
    }
}
