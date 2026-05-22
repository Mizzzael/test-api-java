package com.example.test_java_api.domains.Project.services;

import com.example.test_java_api.domains.Project.DTOs.NewProject;
import com.example.test_java_api.domains.Project.DTOs.ProjectFilter;
import com.example.test_java_api.domains.Project.enums.ProjectStatus;
import com.example.test_java_api.domains.Project.helpers.RiskOfProjectHelper;
import com.example.test_java_api.domains.Project.mappers.ProjectModelMapper;
import com.example.test_java_api.domains.Project.models.Project;
import com.example.test_java_api.domains.Project.specifications.ProjectSpecification;
import com.example.test_java_api.domains.User.enums.UserAssignment;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.domains.User.services.UserService;
import com.example.test_java_api.infra.exceptions.BadRequestException;
import com.example.test_java_api.infra.exceptions.NotFoundException;
import com.example.test_java_api.infra.exceptions.UnauthorizedException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import com.example.test_java_api.domains.Project.repositories.ProjectRepository;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final UserService userService;
    private final ProjectModelMapper projectModelMapper;
    private final RiskOfProjectHelper riskOfProjectHelper;

    public Project createProject(NewProject newProject) {
        Project project = projectModelMapper.newProjectToProject(newProject);

        userService.verifyIfUserAssignmentIsValidForBeAMember(project.getMembers());
        userService.verifyByIdIfMembersCanEnterInAnotherProject(project.getMembers());
        userService.recalcTotalProjectFromUsersAdded(project.getMembers(), false);

        return projectRepository.save(project);
    }

    public Page<Project> findAll(ProjectFilter filter, int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return projectRepository.findAll(
                ProjectSpecification.withFilters(filter),
                pageable
        );
    }

    private Project setManagerByIdIntoProject(Long userId, Project project) {
        Optional<User> user = userService.getUserById(userId);
        if (user.isEmpty()) {
            throw new UnauthorizedException("New manager not found");
        }
        User usr = user.get();

        if (!usr.getAssignment().equals(UserAssignment.MANAGER)) {
            throw new UnauthorizedException("This user is not a manager!");
        }

        project.setManager(usr);
        return project;
    }

    public Project setProjectStatus(Long projectId, int projectStatusCode) {
        if (ProjectStatus.CANCELLED.getCode() == projectStatusCode) {
            return cancelProject(projectId);
        }

        Optional<Project> projectOptional = projectRepository.findById(projectId);
        if (projectOptional.isEmpty()) {
            throw new NotFoundException("Project not found");
        }

        Project project = projectOptional.get();

        if (!project.getActive()) {
            throw new NotFoundException("Project not found");
        }

        if (project.getStatus().equals(ProjectStatus.CLOSED)) {
            throw new BadRequestException("This project is already closed!");
        }

        int difference = Math.max(projectStatusCode, project.getStatus().getCode()) - Math.min(projectStatusCode, project.getStatus().getCode());

        if (difference > 1) {
            throw new BadRequestException(String.format("The project can't change status for %s!", ProjectStatus.fromCode(projectStatusCode).getDescription()));
        }

        if (difference == 0) {
            return project;
        }

        project.setStatus(ProjectStatus.fromCode(projectStatusCode));

        if (project.getStatus().equals(ProjectStatus.CLOSED)) {
            project.setActualEndDate(LocalDate.now());
            if (!project.getMembers().isEmpty())
                userService.recalcTotalProjectFromUsersAdded(project.getMembers(), true);
        }

        return projectRepository.save(project);
    }

    public Project updateProject(Long projectId, NewProject projectDataToUpdate) {
        Optional<Project> currentProject = projectRepository.findById(projectId);
        if (currentProject.isEmpty()) {
            throw new BadRequestException("Project not found");
        } else if (projectDataToUpdate.getMembers().size() > 10) {
            throw new BadRequestException("Project exceeded the members number!");
        }

        Project project = currentProject.get();
        project.setName(projectDataToUpdate.getName());
        project.setDescription(projectDataToUpdate.getDescription());
        project.setTotalBudget(projectDataToUpdate.getTotalBudget());
        project.setUpdatedAt(LocalDate.now());
        project.setExpectedEndDate(projectDataToUpdate.getExpectedEndDate());
        project.setStartDate(projectDataToUpdate.getStartDate());

        if (!project.getManager().getId().equals(projectDataToUpdate.getManagerId())) {
            Project tempProject = setManagerByIdIntoProject(projectDataToUpdate.getManagerId(), project);
            project.setManager(tempProject.getManager());
        }

        project.setRisk(riskOfProjectHelper.getRiskByBudget(project.getTotalBudget(), project.getStartDate(), project.getExpectedEndDate()));
        project.setMembers(userService.updateMembersListToProject(project.getMembers(), projectDataToUpdate.getMembers()));

        return projectRepository.save(project);
    }

    public Project cancelProject(Long projectId) {
        Optional<Project> projectOptional = projectRepository.findById(projectId);
        if (projectOptional.isEmpty()) {
            throw new NotFoundException("Project not found");
        }

        Project project = projectOptional.get();

        if (!project.getActive()) {
            throw new NotFoundException("Project not found");
        }

        if (project.getStatus().equals(ProjectStatus.CANCELLED)) {
            return project;
        }

        ProjectStatus oldProjectStatus = project.getStatus();
        project.setStatus(ProjectStatus.CANCELLED);
        project.setUpdatedAt(LocalDate.now());
        if (!project.getMembers().isEmpty() && !oldProjectStatus.equals(ProjectStatus.CLOSED))
            userService.recalcTotalProjectFromUsersAdded(project.getMembers(), true);
        return projectRepository.save(project);
    }

    public void deleteProject(Long projectId) {
        Optional<Project> projectOptional = projectRepository.findById(projectId);
        if (projectOptional.isEmpty()) {
            throw new NotFoundException("Project not found");
        }

        Project project = projectOptional.get();

        if (!project.getActive()) {
            throw new NotFoundException("Project not found");
        }

        boolean isBlock = ProjectStatus.IN_PROGRESS.equals(project.getStatus()) ||
                ProjectStatus.STARTED.equals(project.getStatus()) ||
                ProjectStatus.CLOSED.equals(project.getStatus());

        if (isBlock) {
            throw new UnauthorizedException(String.format("This project can't be deleted, status %s", project.getStatus().getDescription()));
        }

        project.setActive(false);
        projectRepository.save(project);
        if (!project.getMembers().isEmpty())
            userService.recalcTotalProjectFromUsersAdded(project.getMembers(), true);
    }

}
