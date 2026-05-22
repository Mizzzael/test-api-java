package com.example.test_java_api.domains.Project.mappers;

import com.example.test_java_api.domains.Project.DTOs.NewProject;
import com.example.test_java_api.domains.Project.DTOs.ProjectResponse;
import com.example.test_java_api.domains.Project.enums.ProjectRisk;
import com.example.test_java_api.domains.Project.enums.ProjectStatus;
import com.example.test_java_api.domains.Project.helpers.RiskOfProjectHelper;
import com.example.test_java_api.domains.Project.models.Project;
import com.example.test_java_api.domains.User.DTOs.UserResponse;
import com.example.test_java_api.domains.User.enums.UserAssignment;
import com.example.test_java_api.domains.User.mappers.UserModelMapper;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.domains.User.repositories.UserRepository;
import com.example.test_java_api.infra.exceptions.UnauthorizedException;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@AllArgsConstructor
public class ProjectModelMapper {

    private final UserRepository userRepository;
    private final RiskOfProjectHelper riskOfProjectHelper;
    private final UserModelMapper userModelMapper;

    public Project newProjectToProject(NewProject dto) {
        User manager = userRepository.findById(dto.getManagerId())
                .orElseThrow(() -> new RuntimeException("Manager not found"));

        if (!manager.getAssignment().equals(UserAssignment.MANAGER)) {
            throw new UnauthorizedException("The manager is not valid!");
        }

        List<User> users = dto.getMembers() != null
                ? userRepository.findAllById(dto.getMembers())
                : new ArrayList<>();

        if (users.isEmpty()) {
            throw new UnauthorizedException("The project need to have a min of one member!");
        }

        ProjectRisk risk = riskOfProjectHelper.getRiskByBudget(dto.getTotalBudget(), dto.getStartDate(), dto.getExpectedEndDate());

        return Project.builder()
                .name(dto.getName())
                .startDate(dto.getStartDate())
                .expectedEndDate(dto.getExpectedEndDate())
                .totalBudget(dto.getTotalBudget())
                .description(dto.getDescription())
                .manager(manager)
                .status(ProjectStatus.UNDER_ANALYSIS)
                .risk(risk)
                .members(users)
                .active(true)
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .build();
    }

    public ProjectResponse projectToProjectResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setName(project.getName());
        response.setId(project.getId());
        response.setDescription(project.getDescription());
        UserResponse manager = userModelMapper.toResponse(project.getManager());
        response.setManager(manager);
        response.setExpectedEndDate(project.getExpectedEndDate().toString());

        LocalDate actualEndDate = project.getActualEndDate();
        String actualEndDateString;
        if (actualEndDate != null) {
            actualEndDateString = actualEndDate.toString();
        } else {
            actualEndDateString = "";
        }

        response.setActualEndDate(actualEndDateString);
        response.setStartDate(project.getStartDate().toString());
        response.setRisk(project.getRisk().getDescription());
        response.setStatus(project.getStatus().getDescription());
        response.setTotalBudget(project.getTotalBudget());
        List<UserResponse> members = project.getMembers().stream().map(userModelMapper::toResponse).toList();
        response.setMembers(members);
        return response;
    }

    public Page<ProjectResponse> pageProjectToPageProjectResponse(Page<Project> projects) {
        List<ProjectResponse> projectsList = projects.getContent().stream().map(this::projectToProjectResponse).toList();
        return new PageImpl<>(projectsList, projects.getPageable(), projectsList.size());
    }
}