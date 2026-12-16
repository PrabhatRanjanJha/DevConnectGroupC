package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.exception.ValidationException;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectMemberRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            DeveloperRepository developerRepository,
            SkillRepository skillRepository
    ) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    @Override
    public Project getProjectById(Long projectId) {
        return projectRepository.findById(projectId)
            .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));
    }

    @Override
    public List<Project> getProjectBySkill(String skill) {
        return projectRepository.findByTechStack_NameIgnoreCase(skill);
    }

    @Override
    public List<Project> getProjectByDeveloperId(Long developerId) {
        return projectRepository.findByDeveloperId(developerId);
    }

    @Override
    @Transactional
    public Project createProject(Project project) {
        project.setOwner(resolveOwner(project.getOwner()));
        project.setTechStack(resolveTechStack(project.getTechStack()));
        return projectRepository.save(project);
    }

    @Override
    @Transactional
    public Project replaceProject(Long projectId, Project project) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project", "id", projectId);
        }

        project.setId(projectId);
        project.setOwner(resolveOwner(project.getOwner()));
        project.setTechStack(resolveTechStack(project.getTechStack()));
        return projectRepository.save(project);
    }

    @Override
    @Transactional
    public Project updateProject(Long projectId, Map<String, Object> updatedValues) {
        Optional<Project> foundProject = projectRepository.findById(projectId);
        Project project = foundProject.orElseThrow(
            () -> new ResourceNotFoundException("Project", "id", projectId)
        );
        updatedValues.forEach((field, value) -> {
            switch (field) {
                case "title" -> project.setTitle(String.valueOf(value));
                case "description" -> project.setDescription(String.valueOf(value));
                case "status" -> project.setStatus(parseProjectStatus(String.valueOf(value)));
                case "gitHubUrl" -> project.setGitHubUrl(String.valueOf(value));
                default -> throw new ValidationException(Map.of(field, "Unsupported project field"));
            }
        });
        return projectRepository.save(project);
    }

    @Override
    public List<ProjectMember> getProjectMembers(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project", "id", projectId);
        }
        return projectMemberRepository.findByProject_Id(projectId);
    }

    @Override
    @Transactional
    public ProjectMember addProjectMember(Long projectId, Long developerId, ProjectMemberRole role) {
        if (projectId == null || developerId == null) {
            throw new ValidationException(Map.of("ids", "Project and developer IDs are required"));
        }
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));
        Developer developer = developerRepository.findById(developerId)
            .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
        if (projectMemberRepository.existsByProject_IdAndDeveloper_Id(projectId, developerId)) {
            throw new DuplicateResourceException("ProjectMember", "developerId", developerId);
        }

        return projectMemberRepository.save(new ProjectMember(project, developer, role));
    }

    private Developer resolveOwner(Developer owner) {
        if (owner == null || owner.getId() == null) {
            throw new ValidationException(Map.of("owner", "A project owner ID is required"));
        }
        return developerRepository.findById(owner.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", owner.getId()));
    }

    private List<Skill> resolveTechStack(List<Skill> techStack) {
        if (techStack == null || techStack.isEmpty()) {
            return List.of();
        }

        List<Long> skillIds = techStack.stream().map(Skill::getId).toList();
        if (skillIds.stream().anyMatch(id -> id == null)) {
            throw new ValidationException(Map.of("techStack", "Tech stack skills must reference existing IDs"));
        }
        List<Skill> resolvedSkills = skillRepository.findAllById(skillIds);
        if (resolvedSkills.size() != skillIds.stream().distinct().count()) {
            List<Long> foundIds = resolvedSkills.stream().map(Skill::getId).toList();
            Long missingId = skillIds.stream().filter(id -> !foundIds.contains(id)).findFirst().orElseThrow();
            throw new ResourceNotFoundException("Skill", "id", missingId);
        }
        return resolvedSkills;
    }

    private ProjectStatus parseProjectStatus(String value) {
        try {
            return ProjectStatus.valueOf(value);
        } catch (IllegalArgumentException exception) {
            throw new ValidationException(Map.of(
                "status",
                "Status must be OPEN, IN_PROGRESS, COMPLETED, or CANCELLED"
            ));
        }
    }
}
