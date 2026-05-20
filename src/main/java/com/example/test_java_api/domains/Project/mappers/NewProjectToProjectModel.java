package com.example.test_java_api.domains.Project.mappers;

import com.example.test_java_api.domains.Project.DTOs.NewProject;
import com.example.test_java_api.domains.Project.enums.ProjectRisk;
import com.example.test_java_api.domains.Project.enums.ProjectStatus;
import com.example.test_java_api.domains.Project.helpers.RiskOfProjectHelper;
import com.example.test_java_api.domains.Project.models.Project;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.domains.User.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class NewProjectToProjectModel {

    private final UserRepository userRepository;
    private final RiskOfProjectHelper riskOfProjectHelper;

    public Project toProject(NewProject dto) {
        User manager = userRepository.findById(dto.getManagerId())
                .orElseThrow(() -> new RuntimeException("Manager not found"));

        List<User> users = dto.getMembers() != null
                ? userRepository.findAllById(dto.getMembers())
                : new ArrayList<>();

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
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .build();
    }
}