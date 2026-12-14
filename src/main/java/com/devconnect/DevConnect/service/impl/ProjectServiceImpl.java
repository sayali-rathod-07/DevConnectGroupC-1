package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found with id: " + projectId));
        return toResponse(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return projectRepository.findBySkillIgnoreCase(skill.trim())
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Developer not found with id: " + developerId);
        }
        return projectRepository.findByDeveloperId(developerId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProjectResponse createProject(CreateProjectRequest request) {
        if (request.getProjectTitle() == null || request.getProjectTitle().isBlank()
                || request.getProjectDescription() == null || request.getProjectDescription().isBlank()
                || request.getOwnerId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "projectTitle, projectDescription, and ownerId are required.");
        }

        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Owner developer not found with id: " + request.getOwnerId()));

        String trimmedTitle = request.getProjectTitle().trim();
        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerId(trimmedTitle, owner.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "This developer already has a project with the same title.");
        }

        Project project = new Project();
        project.setProjectTitle(trimmedTitle);
        project.setProjectDescription(request.getProjectDescription().trim());
        project.setProjectOwner(owner);
        project.setSkills(normalizeSkills(request.getSkills()));
        project.setGitHubUrl(request.getGitHubUrl());

        Project saved = projectRepository.save(project);
        return toResponse(saved);
    }

    @Override
    public ProjectResponse replaceProject(Long projectId, UpdateProjectRequest request) {
        Project existing = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found with id: " + projectId));

        if (request.getProjectTitle() == null || request.getProjectTitle().isBlank()
                || request.getProjectDescription() == null || request.getProjectDescription().isBlank()
                || request.getOwnerId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "projectTitle, projectDescription, and ownerId are required.");
        }

        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Owner developer not found with id: " + request.getOwnerId()));

        String trimmedTitle = request.getProjectTitle().trim();
        projectRepository.findByProjectTitleIgnoreCaseAndProjectOwnerId(trimmedTitle, owner.getId())
                .filter(other -> !other.getProjectId().equals(projectId))
                .ifPresent(other -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "This developer already has another project with the same title.");
                });

        existing.setProjectTitle(trimmedTitle);
        existing.setProjectDescription(request.getProjectDescription().trim());
        existing.setProjectOwner(owner);
        existing.setSkills(normalizeSkills(request.getSkills()));
        existing.setGitHubUrl(request.getGitHubUrl());

        Project saved = projectRepository.save(existing);
        return toResponse(saved);
    }

    @Override
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        Project existing = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found with id: " + projectId));

        Developer targetOwner = existing.getProjectOwner();
        if (request.getOwnerId() != null) {
            targetOwner = developerRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Owner developer not found with id: " + request.getOwnerId()));
        }

        String targetTitle = existing.getProjectTitle();
        if (request.getProjectTitle() != null && !request.getProjectTitle().isBlank()) {
            targetTitle = request.getProjectTitle().trim();
        }

        if (request.getOwnerId() != null || (request.getProjectTitle() != null && !request.getProjectTitle().isBlank())) {
            projectRepository.findByProjectTitleIgnoreCaseAndProjectOwnerId(targetTitle, targetOwner.getId())
                    .filter(other -> !other.getProjectId().equals(projectId))
                    .ifPresent(other -> {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT, "This developer already has another project with the same title.");
                    });
        }

        existing.setProjectTitle(targetTitle);
        existing.setProjectOwner(targetOwner);

        if (request.getProjectDescription() != null && !request.getProjectDescription().isBlank()) {
            existing.setProjectDescription(request.getProjectDescription().trim());
        }
        if (request.getSkills() != null) {
            existing.setSkills(normalizeSkills(request.getSkills()));
        }
        if (request.getGitHubUrl() != null) {
            existing.setGitHubUrl(request.getGitHubUrl());
        }

        Project saved = projectRepository.save(existing);
        return toResponse(saved);
    }

    private List<String> normalizeSkills(List<String> skills) {
        if (skills == null || skills.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> unique = new LinkedHashSet<>();
        for (String skill : skills) {
            if (skill != null && !skill.isBlank()) {
                unique.add(skill.trim());
            }
        }
        return new ArrayList<>(unique);
    }

    private ProjectResponse toResponse(Project project) {
        ProjectResponse dto = new ProjectResponse();
        dto.setProjectId(project.getProjectId());
        dto.setProjectTitle(project.getProjectTitle());
        dto.setProjectDescription(project.getProjectDescription());
        dto.setSkills(project.getSkills() == null ? List.of() : new ArrayList<>(project.getSkills()));
        dto.setGitHubUrl(project.getGitHubUrl());
        dto.setProjectCreatedAt(project.getProjectCreatedAt());

        Developer owner = project.getProjectOwner();
        if (owner != null) {
            dto.setOwner(new DeveloperSummaryResponse(
                    owner.getId(),
                    owner.getName(),
                    owner.getEmail(),
                    owner.getCity()
            ));
        }
        return dto;
    }
}