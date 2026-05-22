package com.example.test_java_api.domains.Project.services;

import com.example.test_java_api.domains.Project.DTOs.NewProject;
import com.example.test_java_api.domains.Project.DTOs.ProjectFilter;
import com.example.test_java_api.domains.Project.enums.ProjectRisk;
import com.example.test_java_api.domains.Project.enums.ProjectStatus;
import com.example.test_java_api.domains.Project.helpers.RiskOfProjectHelper;
import com.example.test_java_api.domains.Project.mappers.ProjectModelMapper;
import com.example.test_java_api.domains.Project.models.Project;
import com.example.test_java_api.domains.Project.repositories.ProjectRepository;
import com.example.test_java_api.domains.User.enums.UserAssignment;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.domains.User.services.UserService;
import com.example.test_java_api.infra.exceptions.BadRequestException;
import com.example.test_java_api.infra.exceptions.NotFoundException;
import com.example.test_java_api.infra.exceptions.UnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserService userService;

    @Mock
    private ProjectModelMapper projectModelMapper;

    @Mock
    private RiskOfProjectHelper riskOfProjectHelper;

    @InjectMocks
    private ProjectService projectService;

    private User manager;
    private User employee;
    private Project project;
    private NewProject newProject;

    @BeforeEach
    void setUp() {
        manager = User.builder()
                .id(1L)
                .name("Carlos Manager")
                .username("carlos.manager")
                .password("admin12345678")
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
                .password("admin12345678")
                .assignment(UserAssignment.EMPLOYEE)
                .active(true)
                .totalProjectsIn(0)
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .build();

        project = Project.builder()
                .id(1L)
                .name("Projeto Alpha")
                .startDate(LocalDate.now())
                .expectedEndDate(LocalDate.now().plusMonths(6))
                .totalBudget(new BigDecimal("50000.00"))
                .description("Descrição do projeto")
                .manager(manager)
                .status(ProjectStatus.UNDER_ANALYSIS)
                .risk(ProjectRisk.LOW)
                .active(true)
                .members(new ArrayList<>(List.of(employee)))
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .build();

        newProject = new NewProject(
                "Projeto Alpha",
                LocalDate.now(),
                LocalDate.now().plusMonths(6),
                new BigDecimal("50000.00"),
                "Descrição do projeto",
                1L,
                List.of(2L)
        );
    }

    // =====================
    // createProject
    // =====================

    @Test
    void createProject_WhenValid_ShouldReturnProject() {
        when(projectModelMapper.newProjectToProject(newProject)).thenReturn(project);
        when(projectRepository.save(project)).thenReturn(project);

        Project result = projectService.createProject(newProject);

        assertNotNull(result);
        assertEquals("Projeto Alpha", result.getName());
        verify(userService).verifyIfUserAssignmentIsValidForBeAMember(project.getMembers());
        verify(userService).verifyByIdIfMembersCanEnterInAnotherProject(project.getMembers());
        verify(userService).recalcTotalProjectFromUsersAdded(project.getMembers(), false);
        verify(projectRepository).save(project);
    }

    // =====================
    // findAll
    // =====================

    @Test
    void findAll_ShouldReturnPagedProjects() {
        ProjectFilter filter = new ProjectFilter();
        Page<Project> page = new PageImpl<>(List.of(project));

        when(projectRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        Page<Project> result = projectService.findAll(filter, 0, 10, "createdAt", "desc");

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(projectRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    // =====================
    // setProjectStatus
    // =====================

    @Test
    void setProjectStatus_WhenCancelled_ShouldCallCancelProject() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectRepository.save(any(Project.class))).thenReturn(project);

        Project result = projectService.setProjectStatus(1L, ProjectStatus.CANCELLED.getCode());

        assertEquals(ProjectStatus.CANCELLED, result.getStatus());
    }

    @Test
    void setProjectStatus_WhenProjectNotFound_ShouldThrowNotFoundException() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () ->
                projectService.setProjectStatus(99L, ProjectStatus.ANALYSIS_DONE.getCode())
        );
    }

    @Test
    void setProjectStatus_WhenProjectInactive_ShouldThrowNotFoundException() {
        project.setActive(false);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThrows(NotFoundException.class, () ->
                projectService.setProjectStatus(1L, ProjectStatus.ANALYSIS_DONE.getCode())
        );
    }

    @Test
    void setProjectStatus_WhenAlreadyClosed_ShouldThrowBadRequestException() {
        project.setStatus(ProjectStatus.CLOSED);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThrows(BadRequestException.class, () ->
                projectService.setProjectStatus(1L, ProjectStatus.ANALYSIS_DONE.getCode())
        );
    }

    @Test
    void setProjectStatus_WhenSkippingStatus_ShouldThrowBadRequestException() {
        project.setStatus(ProjectStatus.UNDER_ANALYSIS);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        // Tenta pular de UNDER_ANALYSIS para ANALYSIS_APPROVED (diferença > 1)
        assertThrows(BadRequestException.class, () ->
                projectService.setProjectStatus(1L, ProjectStatus.ANALYSIS_APPROVED.getCode())
        );
    }

    @Test
    void setProjectStatus_WhenSameStatus_ShouldReturnProjectUnchanged() {
        project.setStatus(ProjectStatus.UNDER_ANALYSIS);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        Project result = projectService.setProjectStatus(1L, ProjectStatus.UNDER_ANALYSIS.getCode());

        assertEquals(ProjectStatus.UNDER_ANALYSIS, result.getStatus());
        verify(projectRepository, never()).save(any());
    }

    @Test
    void setProjectStatus_WhenClosing_ShouldSetActualEndDate() {
        project.setStatus(ProjectStatus.IN_PROGRESS);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectRepository.save(any(Project.class))).thenReturn(project);

        Project result = projectService.setProjectStatus(1L, ProjectStatus.CLOSED.getCode());

        assertEquals(ProjectStatus.CLOSED, result.getStatus());
        assertNotNull(result.getActualEndDate());
        verify(userService).recalcTotalProjectFromUsersAdded(project.getMembers(), true);
    }

    // =====================
    // updateProject
    // =====================

    @Test
    void updateProject_WhenValid_ShouldReturnUpdatedProject() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(riskOfProjectHelper.getRiskByBudget(any(), any(), any())).thenReturn(ProjectRisk.LOW);
        when(userService.updateMembersListToProject(any(), any())).thenReturn(List.of(employee));
        when(projectRepository.save(any(Project.class))).thenReturn(project);

        Project result = projectService.updateProject(1L, newProject);

        assertNotNull(result);
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    void updateProject_WhenProjectNotFound_ShouldThrowBadRequestException() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BadRequestException.class, () ->
                projectService.updateProject(99L, newProject)
        );
    }

    @Test
    void updateProject_WhenExceedsMembersLimit_ShouldThrowBadRequestException() {
        newProject.setMembers(List.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThrows(BadRequestException.class, () ->
                projectService.updateProject(1L, newProject)
        );
    }

    @Test
    void updateProject_WhenManagerChanges_ShouldUpdateManager() {
        User newManager = User.builder()
                .id(3L)
                .name("Novo Manager")
                .username("novo.manager")
                .assignment(UserAssignment.MANAGER)
                .active(true)
                .totalProjectsIn(0)
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .build();

        newProject.setManagerId(3L);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(userService.getUserById(3L)).thenReturn(Optional.of(newManager));
        when(riskOfProjectHelper.getRiskByBudget(any(), any(), any())).thenReturn(ProjectRisk.LOW);
        when(userService.updateMembersListToProject(any(), any())).thenReturn(List.of(employee));
        when(projectRepository.save(any(Project.class))).thenReturn(project);

        projectService.updateProject(1L, newProject);

        assertEquals(newManager, project.getManager());
    }

    // =====================
    // cancelProject
    // =====================

    @Test
    void cancelProject_WhenValid_ShouldCancelProject() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectRepository.save(any(Project.class))).thenReturn(project);

        Project result = projectService.cancelProject(1L);

        assertEquals(ProjectStatus.CANCELLED, result.getStatus());
        verify(userService).recalcTotalProjectFromUsersAdded(project.getMembers(), true);
    }

    @Test
    void cancelProject_WhenProjectNotFound_ShouldThrowNotFoundException() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () ->
                projectService.cancelProject(99L)
        );
    }

    @Test
    void cancelProject_WhenProjectInactive_ShouldThrowNotFoundException() {
        project.setActive(false);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThrows(NotFoundException.class, () ->
                projectService.cancelProject(1L)
        );
    }

    @Test
    void cancelProject_WhenAlreadyCancelled_ShouldReturnProjectUnchanged() {
        project.setStatus(ProjectStatus.CANCELLED);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        Project result = projectService.cancelProject(1L);

        assertEquals(ProjectStatus.CANCELLED, result.getStatus());
        verify(projectRepository, never()).save(any());
        verify(userService, never()).recalcTotalProjectFromUsersAdded(any(), anyBoolean());
    }

    // =====================
    // deleteProject
    // =====================

    @Test
    void deleteProject_WhenValid_ShouldDeactivateProject() {
        project.setStatus(ProjectStatus.UNDER_ANALYSIS);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectRepository.save(any(Project.class))).thenReturn(project);

        projectService.deleteProject(1L);

        assertFalse(project.getActive());
        verify(projectRepository).save(project);
        verify(userService).recalcTotalProjectFromUsersAdded(project.getMembers(), true);
    }

    @Test
    void deleteProject_WhenProjectNotFound_ShouldThrowNotFoundException() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () ->
                projectService.deleteProject(99L)
        );
    }

    @Test
    void deleteProject_WhenProjectInactive_ShouldThrowNotFoundException() {
        project.setActive(false);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThrows(NotFoundException.class, () ->
                projectService.deleteProject(1L)
        );
    }

    @Test
    void deleteProject_WhenStatusIsInProgress_ShouldThrowUnauthorizedException() {
        project.setStatus(ProjectStatus.IN_PROGRESS);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThrows(UnauthorizedException.class, () ->
                projectService.deleteProject(1L)
        );
    }

    @Test
    void deleteProject_WhenStatusIsStarted_ShouldThrowUnauthorizedException() {
        project.setStatus(ProjectStatus.STARTED);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThrows(UnauthorizedException.class, () ->
                projectService.deleteProject(1L)
        );
    }

    @Test
    void deleteProject_WhenStatusIsClosed_ShouldThrowUnauthorizedException() {
        project.setStatus(ProjectStatus.CLOSED);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThrows(UnauthorizedException.class, () ->
                projectService.deleteProject(1L)
        );
    }
}