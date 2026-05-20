package com.example.test_java_api.domains.Project.services;

import com.example.test_java_api.domains.Project.DTOs.NewProject;
import com.example.test_java_api.domains.Project.helpers.RiskOfProjectHelper;
import com.example.test_java_api.domains.Project.mappers.NewProjectToProjectModel;
import com.example.test_java_api.domains.Project.models.Project;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.domains.User.repositories.UserRepository;
import com.example.test_java_api.domains.User.services.UserService;
import com.example.test_java_api.infra.exceptions.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.example.test_java_api.domains.Project.repository.ProjectRepository;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final UserService userService;
    private final NewProjectToProjectModel newProjectToProjectModel;
    private final RiskOfProjectHelper riskOfProjectHelper;

    public Project createProject(NewProject newProject) {
        Project project = newProjectToProjectModel.toProject(newProject);
        return projectRepository.save(project);
    }

    private Project setManagerByIdIntoProject(Long userId, Project project) {
        Optional<User> user = userService.getUserById(userId);
        if (user.isEmpty()) {
            throw new UnauthorizedException("New manager not found");
        }

        project.setManager(user.get());
        return project;
    }

    public Project updateProject(Long projectId, NewProject projectDataToUpdate) {
        Optional<Project> currentProject = projectRepository.findById(projectId);
        if (currentProject.isEmpty()) {
            throw new UnauthorizedException("Project not found");
        } else if (projectDataToUpdate.getMembers().size() > 10) {
            throw new UnauthorizedException("Project exceeded the members number!");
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

}
