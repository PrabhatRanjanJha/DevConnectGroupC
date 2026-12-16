package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ValidationException;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.stereotype.Service;

import java.util.Map;

import java.util.List;

@Service
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;

    public SkillServiceImpl(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
    }

    @Override
    public Skill createSkill(Skill skill) {
        if (skill.getName() == null || skill.getName().isBlank()) {
            throw new ValidationException(Map.of("name", "Skill name is required"));
        }
        if (skillRepository.existsByNameIgnoreCase(skill.getName())) {
            throw new DuplicateResourceException("Skill", "name", skill.getName());
        }
        return skillRepository.save(skill);
    }
}
