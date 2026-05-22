package com.example.test_java_api.domains.Project.controllers;

import com.example.test_java_api.domains.Project.DTOs.NewProject;
import com.example.test_java_api.domains.Project.DTOs.ProjectResponse;
import com.example.test_java_api.domains.Project.enums.ProjectRisk;
import com.example.test_java_api.domains.Project.enums.ProjectStatus;
import com.example.test_java_api.domains.Project.mappers.ProjectModelMapper;
import com.example.test_java_api.domains.Project.models.Project;
import com.example.test_java_api.domains.Project.services.ProjectService;
import com.example.test_java_api.domains.User.enums.UserAssignment;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.infra.exceptions.BadRequestException;
import com.example.test_java_api.infra.exceptions.NotFoundException;
import com.example.test_java_api.infra.exceptions.UnauthorizedException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private ProjectModelMapper projectModelMapper;

    private ObjectMapper objectMapper;
    private Project project;
    private ProjectResponse projectResponse;
    private NewProject newProject;
    private User manager;
    private User employee;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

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

        projectResponse = new ProjectResponse();
        projectResponse.setId(1L);
        projectResponse.setName("Projeto Alpha");
        projectResponse.setDescription("Descrição do projeto");
        projectResponse.setStartDate(LocalDate.now().toString());
        projectResponse.setExpectedEndDate(LocalDate.now().plusMonths(6).toString());
        projectResponse.setActualEndDate(null);
        projectResponse.setTotalBudget(new BigDecimal("50000.00"));
        projectResponse.setManager(null);
        projectResponse.setMembers(List.of());
        projectResponse.setStatus(ProjectStatus.UNDER_ANALYSIS.getDescription());
        projectResponse.setRisk(ProjectRisk.LOW.getDescription());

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

    @BeforeEach
    void setUpSecurity() {
        User managerUser = User.builder()
                .id(1L)
                .name("Carlos Manager")
                .username("carlos.manager")
                .assignment(UserAssignment.MANAGER)
                .active(true)
                .totalProjectsIn(0)
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .build();

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                managerUser, null, managerUser.getAuthorities()
        );

        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @AfterEach
    void clearSecurity() {
        SecurityContextHolder.clearContext();
    }

    // =====================
    // POST /project
    // =====================

    @Test
    @WithMockUser(username = "carlos.manager", roles = "MANAGER")
    void createProject_WhenValidAndManager_ShouldReturn201() throws Exception {
        when(projectService.createProject(any(NewProject.class))).thenReturn(project);
        when(projectModelMapper.projectToProjectResponse(any(Project.class))).thenReturn(projectResponse);

        mockMvc.perform(post("/project")
                        .with(user(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newProject)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Projeto Alpha"))
                .andExpect(jsonPath("$.status").value(ProjectStatus.UNDER_ANALYSIS.getDescription()));
    }

    @Test
    @WithMockUser(username = "joao.silva", roles = "EMPLOYEE")
    void createProject_WhenEmployee_ShouldReturn401() throws Exception {
        mockMvc.perform(post("/project")
                        .with(user(employee))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newProject)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createProject_WhenUnauthenticated_ShouldReturn401() throws Exception {
        mockMvc.perform(post("/project")
                        .with(user(employee))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newProject)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "carlos.manager", roles = "MANAGER")
    void createProject_WhenServiceThrowsBadRequest_ShouldReturn400() throws Exception {
        when(projectService.createProject(any(NewProject.class)))
                .thenThrow(new BadRequestException("Invalid data"));

        mockMvc.perform(post("/project")
                        .with(user(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newProject)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid data"));
    }

    // =====================
    // PUT /project/{id}
    // =====================

    @Test
    @WithMockUser(username = "carlos.manager", roles = "MANAGER")
    void updateProject_WhenValidAndManager_ShouldReturn200() throws Exception {
        when(projectService.updateProject(eq(1L), any(NewProject.class))).thenReturn(project);
        when(projectModelMapper.projectToProjectResponse(any(Project.class))).thenReturn(projectResponse);

        mockMvc.perform(put("/project/1")
                        .with(user(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newProject)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Projeto Alpha"));
    }

    @Test
    @WithMockUser(username = "carlos.manager", roles = "MANAGER")
    void updateProject_WhenProjectNotFound_ShouldReturn400() throws Exception {
        when(projectService.updateProject(eq(99L), any(NewProject.class)))
                .thenThrow(new BadRequestException("Project not found"));

        mockMvc.perform(put("/project/99")
                        .with(user(manager))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newProject)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Project not found"));
    }

    @Test
    @WithMockUser(username = "joao.silva", roles = "EMPLOYEE")
    void updateProject_WhenEmployee_ShouldReturn401() throws Exception {
        mockMvc.perform(put("/project/1")
                        .with(user(employee))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newProject)))
                .andExpect(status().isUnauthorized());
    }

    // =====================
    // PATCH /project/{id}/status/{status}
    // =====================

    @Test
    @WithMockUser(username = "carlos.manager", roles = "MANAGER")
    void changeStatus_WhenValidAndManager_ShouldReturn200() throws Exception {
        when(projectService.setProjectStatus(1L, 1)).thenReturn(project);
        when(projectModelMapper.projectToProjectResponse(any(Project.class))).thenReturn(projectResponse);

        mockMvc.perform(patch("/project/1/status/1").with(user(manager)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser(username = "carlos.manager", roles = "MANAGER")
    void changeStatus_WhenProjectNotFound_ShouldReturn404() throws Exception {
        when(projectService.setProjectStatus(99L, 1))
                .thenThrow(new NotFoundException("Project not found"));

        mockMvc.perform(patch("/project/99/status/1").with(user(manager)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Project not found"));
    }

    @Test
    @WithMockUser(username = "carlos.manager", roles = "MANAGER")
    void changeStatus_WhenSkippingStatus_ShouldReturn400() throws Exception {
        when(projectService.setProjectStatus(1L, 3))
                .thenThrow(new BadRequestException("The project can't change status"));

        mockMvc.perform(patch("/project/1/status/3").with(user(manager)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("The project can't change status"));
    }

    @Test
    @WithMockUser(username = "joao.silva", roles = "EMPLOYEE")
    void changeStatus_WhenEmployee_ShouldReturn401() throws Exception {
        mockMvc.perform(patch("/project/1/status/1").with(user(employee)))
                .andExpect(status().isUnauthorized());
    }

    // =====================
    // PATCH /project/{id}/cancel
    // =====================

    @Test
    @WithMockUser(username = "carlos.manager", roles = "MANAGER")
    void cancelProject_WhenValidAndManager_ShouldReturn200() throws Exception {
        project.setStatus(ProjectStatus.CANCELLED);
        when(projectService.cancelProject(1L)).thenReturn(project);
        when(projectModelMapper.projectToProjectResponse(any(Project.class))).thenReturn(projectResponse);

        mockMvc.perform(patch("/project/1/cancel").with(user(manager)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser(username = "carlos.manager", roles = "MANAGER")
    void cancelProject_WhenProjectNotFound_ShouldReturn404() throws Exception {
        when(projectService.cancelProject(99L))
                .thenThrow(new NotFoundException("Project not found"));

        mockMvc.perform(patch("/project/99/cancel").with(user(manager)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Project not found"));
    }

    @Test
    @WithMockUser(username = "joao.silva", roles = "EMPLOYEE")
    void cancelProject_WhenEmployee_ShouldReturn401() throws Exception {
        mockMvc.perform(patch("/project/1/cancel").with(user(employee)))
                .andExpect(status().isUnauthorized());
    }

    // =====================
    // DELETE /project/{id}
    // =====================

    @Test
    @WithMockUser(username = "carlos.manager", roles = "MANAGER")
    void deleteProject_WhenValidAndManager_ShouldReturn200() throws Exception {
        doNothing().when(projectService).deleteProject(1L);

        mockMvc.perform(delete("/project/1").with(user(manager)))
                .andExpect(status().isOk())
                .andExpect(content().string("success"));
    }

    @Test
    @WithMockUser(username = "carlos.manager", roles = "MANAGER")
    void deleteProject_WhenProjectNotFound_ShouldReturn404() throws Exception {
        doThrow(new NotFoundException("Project not found"))
                .when(projectService).deleteProject(99L);

        mockMvc.perform(delete("/project/99").with(user(manager)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Project not found"));
    }

    @Test
    @WithMockUser(username = "carlos.manager", roles = "MANAGER")
    void deleteProject_WhenStatusBlocked_ShouldReturn401() throws Exception {
        doThrow(new UnauthorizedException("This project can't be deleted"))
                .when(projectService).deleteProject(1L);

        mockMvc.perform(delete("/project/1").with(user(manager)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("This project can't be deleted"));
    }

    @Test
    void deleteProject_WhenUnauthenticated_ShouldReturn401() throws Exception {
        mockMvc.perform(delete("/project/1").with(user(employee)))
                .andExpect(status().isUnauthorized());
    }
}
