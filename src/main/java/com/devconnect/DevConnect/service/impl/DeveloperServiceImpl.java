
package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<DeveloperResponse> getAllDevelopers() {
        List<Developer> developers = developerRepository.findAll();
        List<DeveloperResponse> responses = new ArrayList<>();

        for (Developer developer : developers) {
            responses.add(toResponse(developer));
        }

        return responses;
    }

    @Override
    public Optional<DeveloperResponse> getDeveloperById(Long id) {
        Optional<Developer> developer = developerRepository.findById(id);

        if (developer.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(toResponse(developer.get()));
    }

    @Override
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        List<Developer> developers =
                developerRepository.getDeveloperBySkill(skill);

        List<DeveloperResponse> responses = new ArrayList<>();

        for (Developer developer : developers) {
            responses.add(toResponse(developer));
        }

        return responses;
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {

        checkDuplicateEmail(request.getEmail(), null);
        checkDuplicatePhone(request.getPhoneNumber(), null);

        Developer developer = new Developer();

        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());

        developer.setYearsOfExperience(
                request.getYearsOfExperience().doubleValue()
        );

        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setSkills(findSkills(request.getSkillIds()));

        Developer savedDeveloper = developerRepository.save(developer);

        return toResponse(savedDeveloper);
    }

    @Override
    @Transactional
    public Optional<DeveloperResponse> replaceDeveloper(
            Long id,
            UpdateDeveloperRequest request) {

        Optional<Developer> existingOptional =
                developerRepository.findById(id);

        if (existingOptional.isEmpty()) {
            return Optional.empty();
        }

        Developer existing = existingOptional.get();

        checkDuplicateEmail(request.getEmail(), id);
        checkDuplicatePhone(request.getPhoneNumber(), id);

        existing.setName(request.getName());
        existing.setEmail(request.getEmail());
        existing.setPhoneNumber(request.getPhoneNumber());
        existing.setBio(request.getBio());
        existing.setCity(request.getCity());

        existing.setYearsOfExperience(
                request.getYearsOfExperience().doubleValue()
        );

        existing.setGithubInURL(request.getGithubUrl());
        existing.setLinkedInURL(request.getLinkedInUrl());
        existing.setSkills(findSkills(request.getSkillIds()));

        Developer savedDeveloper = developerRepository.save(existing);

        return Optional.of(toResponse(savedDeveloper));
    }

    @Override
    @Transactional
    public Optional<DeveloperResponse> updateDeveloper(
            Long id,
            PatchDeveloperRequest request) {

        Optional<Developer> existingOptional =
                developerRepository.findById(id);

        if (existingOptional.isEmpty()) {
            return Optional.empty();
        }

        Developer developer = existingOptional.get();

        if (request.getName() != null) {
            developer.setName(request.getName());
        }

        if (request.getEmail() != null) {
            checkDuplicateEmail(request.getEmail(), id);
            developer.setEmail(request.getEmail());
        }

        if (request.getPhoneNumber() != null) {
            checkDuplicatePhone(request.getPhoneNumber(), id);
            developer.setPhoneNumber(request.getPhoneNumber());
        }

        if (request.getBio() != null) {
            developer.setBio(request.getBio());
        }

        if (request.getCity() != null) {
            developer.setCity(request.getCity());
        }

        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(
                    request.getYearsOfExperience().doubleValue()
            );
        }

        if (request.getGithubUrl() != null) {
            developer.setGithubInURL(request.getGithubUrl());
        }

        if (request.getLinkedInUrl() != null) {
            developer.setLinkedInURL(request.getLinkedInUrl());
        }

        if (request.getSkillIds() != null) {
            developer.setSkills(findSkills(request.getSkillIds()));
        }

        Developer savedDeveloper = developerRepository.save(developer);

        return Optional.of(toResponse(savedDeveloper));
    }

    private void checkDuplicateEmail(String email, Long currentDeveloperId) {

        Optional<Developer> duplicate =
                developerRepository.findByEmail(email);

        if (duplicate.isPresent()
                && !duplicate.get().getId().equals(currentDeveloperId)) {
            throw new IllegalStateException(
                    "A developer with this email already exists"
            );
        }
    }

    private void checkDuplicatePhone(String phoneNumber, Long currentDeveloperId) {

        Optional<Developer> duplicate =
                developerRepository.findByPhoneNumber(phoneNumber);

        if (duplicate.isPresent()
                && !duplicate.get().getId().equals(currentDeveloperId)) {
            throw new IllegalStateException(
                    "A developer with this phone number already exists"
            );
        }
    }

    private List<Skill> findSkills(List<Long> skillIds) {

        List<Skill> skills = new ArrayList<>();

        if (skillIds == null) {
            return skills;
        }

        Set<Long> seenIds = new HashSet<>();

        for (Long skillId : skillIds) {

            if (!seenIds.add(skillId)) {
                throw new IllegalArgumentException(
                        "Duplicate skill ID: " + skillId
                );
            }

            Skill skill = skillRepository.findById(skillId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Skill not found with ID: " + skillId
                    ));

            skills.add(skill);
        }

        return skills;
    }

    private DeveloperResponse toResponse(Developer developer) {

        DeveloperResponse response = new DeveloperResponse();

        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGithubInURL());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());

        List<Long> skillIds = new ArrayList<>();
        List<String> skillNames = new ArrayList<>();

        for (Skill skill : developer.getSkills()) {
            skillIds.add(skill.getId());
            skillNames.add(skill.getName());
        }

        response.setSkillIds(skillIds);
        response.setSkillNames(skillNames);

        return response;
    }
}
