package com.example.test_java_api.domains.Project.DTOs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
public class ProjectReportResponse {
    private Map<String, Long> projectCountByStatus;
    private Map<String, BigDecimal> totalBudgetByStatus;
    private Double averageClosedProjectDurationInMonths;
    private Long totalUniqueMembersAllocated;
}