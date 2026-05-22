package com.example.test_java_api.domains.Project.DTOs;

import com.example.test_java_api.domains.Project.enums.ProjectRisk;
import com.example.test_java_api.domains.Project.enums.ProjectStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ProjectFilter {
    private String name;
    private ProjectStatus status;
    private ProjectRisk risk;
    private Long managerId;
    private LocalDate startDateFrom;
    private LocalDate startDateTo;
    private BigDecimal minBudget;
    private BigDecimal maxBudget;
}