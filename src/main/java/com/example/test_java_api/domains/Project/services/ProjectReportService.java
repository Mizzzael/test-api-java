package com.example.test_java_api.domains.Project.services;

import com.example.test_java_api.domains.Project.DTOs.ProjectReportResponse;
import com.example.test_java_api.domains.Project.enums.ProjectStatus;
import com.example.test_java_api.domains.Project.models.Project;
import com.example.test_java_api.domains.Project.repositories.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProjectReportService {

    private final ProjectRepository projectRepository;

    @Transactional(readOnly = true)
    public ProjectReportResponse generateReport() {
        return ProjectReportResponse.builder()
                .projectCountByStatus(getProjectCountByStatus())
                .totalBudgetByStatus(getTotalBudgetByStatus())
                .averageClosedProjectDurationInMonths(getAverageClosedProjectDuration())
                .totalUniqueMembersAllocated(getTotalUniqueMembersAllocated())
                .build();
    }

    private Map<String, Long> getProjectCountByStatus() {
        Map<String, Long> result = new HashMap<>();

        projectRepository.countByStatus().forEach(row -> {
            ProjectStatus status = (ProjectStatus) row[0];
            Long count = (Long) row[1];
            result.put(status.getDescription(), count);
        });

        return result;
    }

    private Map<String, BigDecimal> getTotalBudgetByStatus() {
        Map<String, BigDecimal> result = new HashMap<>();

        projectRepository.sumBudgetByStatus().forEach(row -> {
            ProjectStatus status = (ProjectStatus) row[0];
            BigDecimal total = (BigDecimal) row[1];
            result.put(status.getDescription(), total);
        });

        return result;
    }

    private Double getAverageClosedProjectDuration() {
        List<Project> closedProjects = projectRepository.findByStatus(ProjectStatus.CLOSED);

        if (closedProjects.isEmpty()) return 0.0;

        double average = closedProjects.stream()
                .mapToLong(project -> ChronoUnit.MONTHS.between(
                        project.getStartDate(),
                        project.getActualEndDate()
                ))
                .average()
                .orElse(0.0);

        return BigDecimal.valueOf(average)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private Long getTotalUniqueMembersAllocated() {
        return projectRepository.countUniqueMembersAllocated();
    }
}
