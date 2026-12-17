package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.exception.ValidationException;
import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Map;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository
    ) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<DeveloperResponse> getAllDevelopers(Pageable pageable) {
        Page<DeveloperResponse> page =
            developerRepository.findAll(normalizePageable(pageable)).map(this::toResponse);
        return PageResponseDTO.of(page);
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        Developer developer = developerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));
        return toResponse(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<DeveloperResponse> getDeveloperBySkill(String skill, Pageable pageable) {
        if (skill == null || skill.isBlank()) {
            throw new ValidationException(Map.of("skill", "Skill is required"));
        }
        Page<DeveloperResponse> page =
            developerRepository.getDeveloperBySkill(skill.trim(), normalizePageable(pageable)).map(this::toResponse);
        return PageResponseDTO.of(page);
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        developerRepository.findByEmailOrPhoneNumber(request.getEmail(), request.getPhoneNumber())
            .ifPresent(existing -> {
                if (existing.getEmail().equalsIgnoreCase(request.getEmail())) {
                    throw new DuplicateResourceException("Developer", "email", request.getEmail());
                }
                throw new DuplicateResourceException("Developer", "phoneNumber", request.getPhoneNumber());
            });

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setYearsOfExperience(request.getYearsOfExperience().doubleValue());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        return toResponse(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponse addSkillsToDeveloper(Long developerId, List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            throw new ValidationException(Map.of("skillIds", "At least one skill ID is required"));
        }

        Developer developer = developerRepository.findById(developerId)
            .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
        List<Skill> skills = skillRepository.findAllById(skillIds);
        if (skills.size() != skillIds.stream().distinct().count()) {
            List<Long> foundIds = skills.stream().map(Skill::getId).toList();
            Long missingId = skillIds.stream().filter(id -> !foundIds.contains(id)).findFirst().orElseThrow();
            throw new ResourceNotFoundException("Skill", "id", missingId);
        }

        developer.addSkills(skills);
        return toResponse(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, UpdateDeveloperRequestDTO request) {
        return updateDeveloperFields(id, request);
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, UpdateDeveloperRequestDTO request) {
        return updateDeveloperFields(id, request);
    }

    private DeveloperResponse updateDeveloperFields(Long id, UpdateDeveloperRequestDTO request) {
        Developer developer = developerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));

        if (request.getName() != null) {
            developer.setName(request.getName());
        }
        if (request.getEmail() != null && !request.getEmail().equalsIgnoreCase(developer.getEmail())) {
            developerRepository.findByEmail(request.getEmail()).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new DuplicateResourceException("Developer", "email", request.getEmail());
                }
            });
            developer.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null && !request.getPhoneNumber().equals(developer.getPhoneNumber())) {
            developerRepository.findByPhoneNumber(request.getPhoneNumber()).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new DuplicateResourceException("Developer", "phoneNumber", request.getPhoneNumber());
                }
            });
            developer.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getBio() != null) {
            developer.setBio(request.getBio());
        }
        if (request.getCity() != null) {
            developer.setCity(request.getCity());
        }
        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience().doubleValue());
        }
        if (request.getGithubUrl() != null) {
            developer.setGithubInURL(request.getGithubUrl());
        }
        if (request.getLinkedInUrl() != null) {
            developer.setLinkedInURL(request.getLinkedInUrl());
        }
        return toResponse(developerRepository.save(developer));
    }

    private DeveloperResponse toResponse(Developer developer) {
        return new DeveloperResponse(
            developer.getId(),
            developer.getName(),
            developer.getEmail(),
            developer.getPhoneNumber(),
            developer.getBio(),
            developer.getCity(),
            developer.getSkills().stream().map(Skill::getName).sorted().toList(),
            developer.getLinkedInURL(),
            developer.getGithubInURL(),
            developer.getYearsOfExperience()
        );
    }

    private Pageable normalizePageable(Pageable pageable) {
        int pageNumber = pageable == null ? 0 : Math.max(pageable.getPageNumber(), 0);
        int pageSize = pageable == null ? 20 : Math.min(Math.max(pageable.getPageSize(), 1), 100);
        Sort sort = pageable == null || pageable.getSort().isUnsorted()
            ? Sort.by(Sort.Direction.ASC, "id")
            : pageable.getSort();
        return PageRequest.of(pageNumber, pageSize, sort);
    }
}
