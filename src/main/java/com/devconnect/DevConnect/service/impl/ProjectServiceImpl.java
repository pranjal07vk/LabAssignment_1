
package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequest;
import com.devconnect.DevConnect.dto.project.ProjectMemberResponse;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillRepository skillRepository
    ) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public Optional<ProjectResponse> getProjectById(Long projectId) {
        return projectRepository.findById(projectId)
                .map(this::toResponse);
    }

    @Override
    public List<ProjectResponse> getProjectBySkill(String skill) {
        return projectRepository.findProjectsBySkill(skill)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        return projectRepository.findProjectsByDeveloperId(developerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        Project project = new Project();

        applyAllFields(project, request);

        Project savedProject = projectRepository.save(project);

        return toResponse(savedProject);
    }

    @Override
    @Transactional
    public Optional<ProjectResponse> replaceProject(
            Long projectId,
            UpdateProjectRequest request
    ) {
        Optional<Project> optionalProject =
                projectRepository.findById(projectId);

        if (optionalProject.isEmpty()) {
            return Optional.empty();
        }

        Project project = optionalProject.get();

        // Replace editable fields only.
        // The existing ID and creation timestamp are preserved.
        applyAllFields(project, request);

        Project savedProject = projectRepository.save(project);

        return Optional.of(toResponse(savedProject));
    }

    @Override
    @Transactional
    public Optional<ProjectResponse> updateProject(
            Long projectId,
            PatchProjectRequest request
    ) {
        Optional<Project> optionalProject =
                projectRepository.findById(projectId);

        if (optionalProject.isEmpty()) {
            return Optional.empty();
        }

        Project project = optionalProject.get();

        if (request.getProjectTitle() != null) {
            project.setProjectTitle(request.getProjectTitle());
        }

        if (request.getProjectDescription() != null) {
            project.setProjectDescription(
                    request.getProjectDescription()
            );
        }

        if (request.getSkills() != null) {
            replaceSkills(project, request.getSkills());
        }

        if (request.getOwnerId() != null) {
            project.setProjectOwner(findDeveloper(request.getOwnerId()));
        }

        if (request.getTechStackIds() != null) {
            replaceTechStack(project, request.getTechStackIds());
        }

        if (request.getMembers() != null) {
            replaceMembers(project, request.getMembers());
        }

        if (request.getGitHubUrl() != null) {
            project.setGitHubUrl(request.getGitHubUrl());
        }

        Project savedProject = projectRepository.save(project);

        return Optional.of(toResponse(savedProject));
    }

    // Applies every editable field for CREATE and PUT.
    private void applyAllFields(
            Project project,
            CreateProjectRequest request
    ) {
        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(
                request.getProjectDescription()
        );

        replaceSkills(project, request.getSkills());

        project.setProjectOwner(
                findDeveloper(request.getOwnerId())
        );

        replaceTechStack(project, request.getTechStackIds());

        replaceMembers(project, request.getMembers());

        project.setGitHubUrl(request.getGitHubUrl());
    }

    // Finds a developer or rejects an unknown ID.
    private Developer findDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Developer not found: " + developerId
                        )
                );
    }

    // Resolves skill IDs and preserves their request order.
    private List<Skill> findSkills(List<Long> skillIds) {
        List<Skill> result = new ArrayList<>();

        if (skillIds == null || skillIds.isEmpty()) {
            return result;
        }

        Set<Long> uniqueIds = new HashSet<>();

        for (Long skillId : skillIds) {
            if (!uniqueIds.add(skillId)) {
                throw new IllegalArgumentException(
                        "Duplicate skill ID: " + skillId
                );
            }

            Skill skill = skillRepository.findById(skillId)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Skill not found: " + skillId
                            )
                    );

            result.add(skill);
        }

        return result;
    }

    // Creates project-member relationships from developer IDs.
    private List<ProjectMember> createMembers(
            List<ProjectMemberRequest> memberRequests,
            Project project
    ) {
        List<ProjectMember> members = new ArrayList<>();

        if (memberRequests == null || memberRequests.isEmpty()) {
            return members;
        }

        Set<Long> uniqueDeveloperIds = new HashSet<>();

        for (ProjectMemberRequest request : memberRequests) {
            Long developerId = request.getDeveloperId();

            if (!uniqueDeveloperIds.add(developerId)) {
                throw new IllegalArgumentException(
                        "Duplicate project member: " + developerId
                );
            }

            Developer developer = findDeveloper(developerId);

            ProjectMember member = new ProjectMember();
            member.setDeveloper(developer);
            member.setProject(project);
            member.setRole(request.getRole());

            members.add(member);
        }

        return members;
    }

    // Converts a database entity into an API response DTO.
    private ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();

        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(
                project.getProjectDescription()
        );

        response.setSkills(
                new ArrayList<>(project.getSkills())
        );

        response.setOwnerId(
                project.getProjectOwner().getId()
        );

        response.setOwnerName(
                project.getProjectOwner().getName()
        );

        response.setProjectCreatedAt(
                project.getProjectCreatedAt()
        );

        response.setGitHubUrl(project.getGitHubUrl());

        List<ProjectMemberResponse> memberResponses =
                new ArrayList<>();

        for (ProjectMember member : project.getMembers()) {
            ProjectMemberResponse memberResponse =
                    new ProjectMemberResponse();

            memberResponse.setDeveloperId(
                    member.getDeveloper().getId()
            );

            memberResponse.setDeveloperName(
                    member.getDeveloper().getName()
            );

            memberResponse.setRole(member.getRole());
            memberResponse.setJoinedAt(member.getJoinedAt());

            memberResponses.add(memberResponse);
        }

        response.setMembers(memberResponses);

        List<Long> techStackIds = new ArrayList<>();
        List<String> techStackNames = new ArrayList<>();

        for (Skill skill : project.getTechStack()) {
            techStackIds.add(skill.getId());
            techStackNames.add(skill.getName());
        }

        response.setTechStackIds(techStackIds);
        response.setTechStackNames(techStackNames);

        return response;
    }

    private void replaceSkills(Project project, List<String> skills) {
        project.getSkills().clear();

        if (skills != null) {
            project.getSkills().addAll(skills);
        }
    }

    private void replaceTechStack(Project project, List<Long> skillIds) {
        project.getTechStack().clear();
        project.getTechStack().addAll(findSkills(skillIds));
    }

    private void replaceMembers(
        Project project,
        List<ProjectMemberRequest> requests
    ) {
        Set<Long> requestedDeveloperIds = new HashSet<>();

        // First, reject duplicate developer IDs.
        for (ProjectMemberRequest request : requests) {
            Long developerId = request.getDeveloperId();

            if (!requestedDeveloperIds.add(developerId)) {
                throw new IllegalArgumentException(
                    "Duplicate project member: " + developerId
                );
            }
        }

        // Update existing members or add genuinely new members.
        for (ProjectMemberRequest request : requests) {
            Developer developer = findDeveloper(request.getDeveloperId());

            ProjectMember existingMember = null;

            for (ProjectMember member : project.getMembers()) {
                if (member.getDeveloper().getId().equals(request.getDeveloperId())) {
                    existingMember = member;
                    break;
                }
            }

            if (existingMember != null) {
                // Keep the existing record and its joinedAt timestamp.
                existingMember.setRole(request.getRole());
            } else {
                // Insert only if this developer is not already a member.
                ProjectMember newMember = new ProjectMember();
                newMember.setDeveloper(developer);
                newMember.setProject(project);
                newMember.setRole(request.getRole());

                project.getMembers().add(newMember);
            }
        }

        // Remove members that are absent from the replacement request.
        project.getMembers().removeIf(
            member -> !requestedDeveloperIds.contains(
                member.getDeveloper().getId()
            )
        );
    }
}
