package com.example.test_java_api.domains.Project.services;

import com.example.test_java_api.domains.Project.DTOs.ProjectReportResponse;
import com.example.test_java_api.domains.Project.enums.ProjectRisk;
import com.example.test_java_api.domains.Project.enums.ProjectStatus;
import com.example.test_java_api.domains.Project.models.Project;
import com.example.test_java_api.domains.Project.repositories.ProjectRepository;
import com.example.test_java_api.domains.User.enums.UserAssignment;
import com.example.test_java_api.domains.User.models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectReportServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectReportService projectReportService;

    private User employee;
    private User manager;
    private Project projectUnderAnalysis;
    private Project projectInProgress;
    private Project projectClosed;

    @BeforeEach
    void setUp() {
        manager = User.builder()
                .id(1L)
                .name("Carlos Manager")
                .username("carlos.manager")
                .assignment(UserAssignment.MANAGER)
                .active(true)
                .totalProjectsIn(0)
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .build();

        employee = User.builder()
                .id(2L)
                .name("João Silva")
                .username("joao.silva")
                .assignment(UserAssignment.EMPLOYEE)
                .active(true)
                .totalProjectsIn(1)
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .build();

        projectUnderAnalysis = Project.builder()
                .id(1L)
                .name("Projeto Alpha")
                .startDate(LocalDate.now())
                .expectedEndDate(LocalDate.now().plusMonths(6))
                .totalBudget(new BigDecimal("50000.00"))
                .description("Descrição")
                .manager(manager)
                .status(ProjectStatus.UNDER_ANALYSIS)
                .risk(ProjectRisk.LOW)
                .active(true)
                .members(new ArrayList<>(List.of(employee)))
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .build();

        projectInProgress = Project.builder()
                .id(2L)
                .name("Projeto Beta")
                .startDate(LocalDate.now())
                .expectedEndDate(LocalDate.now().plusMonths(3))
                .totalBudget(new BigDecimal("30000.00"))
                .description("Descrição")
                .manager(manager)
                .status(ProjectStatus.IN_PROGRESS)
                .risk(ProjectRisk.MEDIUM)
                .active(true)
                .members(new ArrayList<>(List.of(employee)))
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .build();

        projectClosed = Project.builder()
                .id(3L)
                .name("Projeto Gamma")
                .startDate(LocalDate.now().minusMonths(6))
                .expectedEndDate(LocalDate.now().minusMonths(1))
                .actualEndDate(LocalDate.now())
                .totalBudget(new BigDecimal("20000.00"))
                .description("Descrição")
                .manager(manager)
                .status(ProjectStatus.CLOSED)
                .risk(ProjectRisk.HIGH)
                .active(true)
                .members(new ArrayList<>(List.of(employee)))
                .createdAt(LocalDate.now().minusMonths(6))
                .updatedAt(LocalDate.now())
                .build();
    }

    // =====================
    // generateReport
    // =====================

    @Test
    void generateReport_ShouldReturnCompleteReport() {
        when(projectRepository.countByStatus()).thenReturn(List.of(
                new Object[]{ProjectStatus.UNDER_ANALYSIS, 1L},
                new Object[]{ProjectStatus.IN_PROGRESS, 1L}
        ));
        when(projectRepository.sumBudgetByStatus()).thenReturn(List.of(
                new Object[]{ProjectStatus.UNDER_ANALYSIS, new BigDecimal("50000.00")},
                new Object[]{ProjectStatus.IN_PROGRESS, new BigDecimal("30000.00")}
        ));
        when(projectRepository.findByStatus(ProjectStatus.CLOSED)).thenReturn(List.of(projectClosed));
        when(projectRepository.countUniqueMembersAllocated()).thenReturn(1L);

        ProjectReportResponse result = projectReportService.generateReport();

        assertNotNull(result);
        assertNotNull(result.getProjectCountByStatus());
        assertNotNull(result.getTotalBudgetByStatus());
        assertNotNull(result.getAverageClosedProjectDurationInMonths());
        assertNotNull(result.getTotalUniqueMembersAllocated());
    }

    // =====================
    // getProjectCountByStatus
    // =====================

    @Test
    void generateReport_WhenMultipleStatuses_ShouldReturnCorrectCounts() {
        when(projectRepository.countByStatus()).thenReturn(List.of(
                new Object[]{ProjectStatus.UNDER_ANALYSIS, 3L},
                new Object[]{ProjectStatus.IN_PROGRESS, 5L},
                new Object[]{ProjectStatus.CLOSED, 2L}
        ));
        when(projectRepository.sumBudgetByStatus()).thenReturn(List.of());
        when(projectRepository.findByStatus(ProjectStatus.CLOSED)).thenReturn(List.of());
        when(projectRepository.countUniqueMembersAllocated()).thenReturn(0L);

        ProjectReportResponse result = projectReportService.generateReport();

        assertEquals(3L, result.getProjectCountByStatus().get(ProjectStatus.UNDER_ANALYSIS.getDescription()));
        assertEquals(5L, result.getProjectCountByStatus().get(ProjectStatus.IN_PROGRESS.getDescription()));
        assertEquals(2L, result.getProjectCountByStatus().get(ProjectStatus.CLOSED.getDescription()));
    }

    @Test
    void generateReport_WhenNoProjects_ShouldReturnEmptyCountMap() {
        when(projectRepository.countByStatus()).thenReturn(List.of());
        when(projectRepository.sumBudgetByStatus()).thenReturn(List.of());
        when(projectRepository.findByStatus(ProjectStatus.CLOSED)).thenReturn(List.of());
        when(projectRepository.countUniqueMembersAllocated()).thenReturn(0L);

        ProjectReportResponse result = projectReportService.generateReport();

        assertTrue(result.getProjectCountByStatus().isEmpty());
    }

    // =====================
    // getTotalBudgetByStatus
    // =====================

    @Test
    void generateReport_WhenMultipleStatuses_ShouldReturnCorrectBudgets() {
        when(projectRepository.countByStatus()).thenReturn(List.of());
        when(projectRepository.sumBudgetByStatus()).thenReturn(List.of(
                new Object[]{ProjectStatus.UNDER_ANALYSIS, new BigDecimal("50000.00")},
                new Object[]{ProjectStatus.IN_PROGRESS, new BigDecimal("30000.00")}
        ));
        when(projectRepository.findByStatus(ProjectStatus.CLOSED)).thenReturn(List.of());
        when(projectRepository.countUniqueMembersAllocated()).thenReturn(0L);

        ProjectReportResponse result = projectReportService.generateReport();

        assertEquals(new BigDecimal("50000.00"), result.getTotalBudgetByStatus().get(ProjectStatus.UNDER_ANALYSIS.getDescription()));
        assertEquals(new BigDecimal("30000.00"), result.getTotalBudgetByStatus().get(ProjectStatus.IN_PROGRESS.getDescription()));
    }

    @Test
    void generateReport_WhenNoProjects_ShouldReturnEmptyBudgetMap() {
        when(projectRepository.countByStatus()).thenReturn(List.of());
        when(projectRepository.sumBudgetByStatus()).thenReturn(List.of());
        when(projectRepository.findByStatus(ProjectStatus.CLOSED)).thenReturn(List.of());
        when(projectRepository.countUniqueMembersAllocated()).thenReturn(0L);

        ProjectReportResponse result = projectReportService.generateReport();

        assertTrue(result.getTotalBudgetByStatus().isEmpty());
    }

    // =====================
    // getAverageClosedProjectDuration
    // =====================

    @Test
    void generateReport_WhenNoClosedProjects_ShouldReturnZeroDuration() {
        when(projectRepository.countByStatus()).thenReturn(List.of());
        when(projectRepository.sumBudgetByStatus()).thenReturn(List.of());
        when(projectRepository.findByStatus(ProjectStatus.CLOSED)).thenReturn(List.of());
        when(projectRepository.countUniqueMembersAllocated()).thenReturn(0L);

        ProjectReportResponse result = projectReportService.generateReport();

        assertEquals(0.0, result.getAverageClosedProjectDurationInMonths());
    }

    @Test
    void generateReport_WhenOneClosedProject_ShouldReturnCorrectDuration() {
        when(projectRepository.countByStatus()).thenReturn(List.of());
        when(projectRepository.sumBudgetByStatus()).thenReturn(List.of());
        when(projectRepository.findByStatus(ProjectStatus.CLOSED)).thenReturn(List.of(projectClosed));
        when(projectRepository.countUniqueMembersAllocated()).thenReturn(0L);

        ProjectReportResponse result = projectReportService.generateReport();

        assertEquals(6.0, result.getAverageClosedProjectDurationInMonths());
    }

    @Test
    void generateReport_WhenMultipleClosedProjects_ShouldReturnAverageDuration() {
        Project anotherClosedProject = Project.builder()
                .id(4L)
                .name("Projeto Delta")
                .startDate(LocalDate.now().minusMonths(4))
                .actualEndDate(LocalDate.now())
                .status(ProjectStatus.CLOSED)
                .active(true)
                .members(new ArrayList<>())
                .createdAt(LocalDate.now().minusMonths(4))
                .updatedAt(LocalDate.now())
                .build();

        when(projectRepository.countByStatus()).thenReturn(List.of());
        when(projectRepository.sumBudgetByStatus()).thenReturn(List.of());
        when(projectRepository.findByStatus(ProjectStatus.CLOSED)).thenReturn(List.of(projectClosed, anotherClosedProject));
        when(projectRepository.countUniqueMembersAllocated()).thenReturn(0L);

        ProjectReportResponse result = projectReportService.generateReport();

        // projectClosed: 6 meses, anotherClosedProject: 4 meses → média: 5.0
        assertEquals(5.0, result.getAverageClosedProjectDurationInMonths());
    }

    // =====================
    // getTotalUniqueMembersAllocated
    // =====================

    @Test
    void generateReport_WhenMembersAllocated_ShouldReturnCorrectCount() {
        when(projectRepository.countByStatus()).thenReturn(List.of());
        when(projectRepository.sumBudgetByStatus()).thenReturn(List.of());
        when(projectRepository.findByStatus(ProjectStatus.CLOSED)).thenReturn(List.of());
        when(projectRepository.countUniqueMembersAllocated()).thenReturn(5L);

        ProjectReportResponse result = projectReportService.generateReport();

        assertEquals(5L, result.getTotalUniqueMembersAllocated());
    }

    @Test
    void generateReport_WhenNoMembersAllocated_ShouldReturnZero() {
        when(projectRepository.countByStatus()).thenReturn(List.of());
        when(projectRepository.sumBudgetByStatus()).thenReturn(List.of());
        when(projectRepository.findByStatus(ProjectStatus.CLOSED)).thenReturn(List.of());
        when(projectRepository.countUniqueMembersAllocated()).thenReturn(0L);

        ProjectReportResponse result = projectReportService.generateReport();

        assertEquals(0L, result.getTotalUniqueMembersAllocated());
    }
}