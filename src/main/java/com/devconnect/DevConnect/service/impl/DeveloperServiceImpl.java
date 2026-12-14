package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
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
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found with id: " + id));
        return toResponse(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return developerRepository.getDeveloperBySkill(skill.trim())
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public DeveloperResponse createDeveloper(CreateDeveloperRequest createDeveloperRequest) {
        validateRequiredFields(
                createDeveloperRequest.getName(),
                createDeveloperRequest.getEmail(),
                createDeveloperRequest.getPhoneNumber(),
                createDeveloperRequest.getBio()
        );

        if (developerRepository.existsByEmailIgnoreCase(createDeveloperRequest.getEmail().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A developer with this email already exists.");
        }
        if (developerRepository.existsByPhoneNumber(createDeveloperRequest.getPhoneNumber().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A developer with this phone number already exists.");
        }

        Developer developer = new Developer();
        developer.setName(createDeveloperRequest.getName().trim());
        developer.setEmail(createDeveloperRequest.getEmail().trim());
        developer.setPhoneNumber(createDeveloperRequest.getPhoneNumber().trim());
        developer.setBio(createDeveloperRequest.getBio().trim());
        developer.setCity(createDeveloperRequest.getCity());
        developer.setYearsOfExperience(createDeveloperRequest.getYearsOfExperience());
        developer.setGithubInURL(createDeveloperRequest.getGithubUrl());
        developer.setLinkedInURL(createDeveloperRequest.getLinkedInUrl());
        developer.setSkills(resolveSkills(createDeveloperRequest.getSkills()));

        Developer saved = developerRepository.save(developer);
        return toResponse(saved);
    }

    @Override
    public DeveloperResponse replaceDeveloper(Long id, UpdateDeveloperRequest request) {
        Developer existing = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found with id: " + id));

        validateRequiredFields(request.getName(), request.getEmail(), request.getPhoneNumber(), request.getBio());

        developerRepository.findByEmail(request.getEmail().trim())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already in use by another developer.");
                });

        developerRepository.findByPhoneNumber(request.getPhoneNumber().trim())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number is already in use by another developer.");
                });

        existing.setName(request.getName().trim());
        existing.setEmail(request.getEmail().trim());
        existing.setPhoneNumber(request.getPhoneNumber().trim());
        existing.setBio(request.getBio().trim());
        existing.setCity(request.getCity());
        existing.setYearsOfExperience(request.getYearsOfExperience());
        existing.setGithubInURL(request.getGithubUrl());
        existing.setLinkedInURL(request.getLinkedInUrl());
        existing.setSkills(resolveSkills(request.getSkills()));

        Developer saved = developerRepository.save(existing);
        return toResponse(saved);
    }

    @Override
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        Developer existing = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found with id: " + id));

        if (request.getName() != null && !request.getName().isBlank()) {
            existing.setName(request.getName().trim());
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String trimmedEmail = request.getEmail().trim();
            developerRepository.findByEmail(trimmedEmail)
                    .filter(other -> !other.getId().equals(id))
                    .ifPresent(other -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already in use by another developer.");
                    });
            existing.setEmail(trimmedEmail);
        }
        if (request.getPhoneNumber() != null && !request.getPhoneNumber().isBlank()) {
            String trimmedPhone = request.getPhoneNumber().trim();
            developerRepository.findByPhoneNumber(trimmedPhone)
                    .filter(other -> !other.getId().equals(id))
                    .ifPresent(other -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number is already in use by another developer.");
                    });
            existing.setPhoneNumber(trimmedPhone);
        }
        if (request.getBio() != null && !request.getBio().isBlank()) {
            existing.setBio(request.getBio().trim());
        }
        if (request.getCity() != null) {
            existing.setCity(request.getCity());
        }
        if (request.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getGithubUrl() != null) {
            existing.setGithubInURL(request.getGithubUrl());
        }
        if (request.getLinkedInUrl() != null) {
            existing.setLinkedInURL(request.getLinkedInUrl());
        }
        if (request.getSkills() != null) {
            existing.setSkills(resolveSkills(request.getSkills()));
        }

        Developer saved = developerRepository.save(existing);
        return toResponse(saved);
    }

    private void validateRequiredFields(String name, String email, String phoneNumber, String bio) {
        if (name == null || name.isBlank()
                || email == null || email.isBlank()
                || phoneNumber == null || phoneNumber.isBlank()
                || bio == null || bio.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "name, email, phoneNumber, and bio are required.");
        }
    }

    private List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> uniqueNames = new LinkedHashSet<>();
        for (String raw : skillNames) {
            if (raw != null && !raw.isBlank()) {
                uniqueNames.add(raw.trim());
            }
        }
        List<Skill> resolved = new ArrayList<>();
        for (String name : uniqueNames) {
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name)));
            resolved.add(skill);
        }
        return resolved;
    }

    private DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse dto = new DeveloperResponse();
        dto.setId(developer.getId());
        dto.setName(developer.getName());
        dto.setEmail(developer.getEmail());
        dto.setPhoneNumber(developer.getPhoneNumber());
        dto.setBio(developer.getBio());
        dto.setCity(developer.getCity());
        dto.setYearsOfExperience(developer.getYearsOfExperience());
        dto.setGithubUrl(developer.getGithubInURL());
        dto.setLinkedInUrl(developer.getLinkedInURL());
        dto.setCreatedAt(developer.getCreatedAt());
        dto.setUpdatedAt(developer.getUpdatedAt());

        List<String> skillNames = (developer.getSkills() == null)
                ? List.of()
                : developer.getSkills().stream().map(Skill::getName).collect(Collectors.toList());
        dto.setSkills(skillNames);

        List<Long> ownedIds = (developer.getOwnedProjects() == null)
                ? List.of()
                : developer.getOwnedProjects().stream().map(Project::getProjectId).collect(Collectors.toList());
        dto.setOwnedProjectIds(ownedIds);

        return dto;
    }
}