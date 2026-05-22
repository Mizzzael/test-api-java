package com.example.test_java_api.domains.Project.controllers;

import com.example.test_java_api.domains.Project.DTOs.ProjectFilter;
import com.example.test_java_api.domains.Project.DTOs.ProjectReportResponse;
import com.example.test_java_api.domains.Project.DTOs.ProjectResponse;
import com.example.test_java_api.domains.Project.mappers.ProjectModelMapper;
import com.example.test_java_api.domains.Project.models.Project;
import com.example.test_java_api.domains.Project.services.ProjectReportService;
import com.example.test_java_api.domains.Project.services.ProjectService;
import com.example.test_java_api.domains.User.enums.UserAssignment;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.infra.services.UserAuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProjectsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private ProjectModelMapper projectModelMapper;

    @MockitoBean
    private ProjectReportService projectReportService;

    @MockitoBean(name = "userAuthorizationService")
    private UserAuthorizationService userAuthorizationService;

    private ProjectResponse projectResponse;
    private ProjectReportResponse reportResponse;
    private User employee;
    private User manager;

    @BeforeEach
    void setUp() {
        projectResponse = new ProjectResponse();
        projectResponse.setId(1L);
        projectResponse.setName("Projeto Teste");
        projectResponse.setDescription("Descrição Fictícia");
        projectResponse.setStatus("EM_ANDAMENTO");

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

        // CORREÇÃO: Atribuição usando os campos reais do seu DTO
        reportResponse = ProjectReportResponse.builder()
                .projectCountByStatus(Map.of("EM_ANDAMENTO", 5L, "CONCLUIDO", 2L))
                .totalBudgetByStatus(Map.of("EM_ANDAMENTO", new BigDecimal("150000.00")))
                .averageClosedProjectDurationInMonths(3.5)
                .totalUniqueMembersAllocated(12L)
                .build();
    }

    // ==========================================
    // GET /projects (findAll)
    // ==========================================

    @Test
    @WithMockUser(username = "any.user")
    void findAll_WhenAuthenticated_ShouldReturn200AndPage() throws Exception {
        Page<Project> emptyProjectPage = new PageImpl<>(List.of());
        when(projectService.findAll(any(ProjectFilter.class), anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(emptyProjectPage);

        Page<ProjectResponse> mockPageResponse = new PageImpl<>(List.of(projectResponse), PageRequest.of(0, 10), 1);
        when(projectModelMapper.pageProjectToPageProjectResponse(any(Page.class)))
                .thenReturn(mockPageResponse);

        mockMvc.perform(get("/projects")
                        .with(user(manager))
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "createdAt")
                        .param("sortDir", "desc")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].name").value("Projeto Teste"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void findAll_WhenUnauthenticated_ShouldReturn401() throws Exception {
        mockMvc.perform(get("/projects")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    // ==========================================
    // GET /projects/report (getReport)
    // ==========================================

    @Test
    @WithMockUser(username = "carlos.manager", roles = "MANAGER")
    void getReport_WhenUserIsManager_ShouldReturn200AndReport() throws Exception {
        when(userAuthorizationService.isManager(any())).thenReturn(true);
        when(projectReportService.generateReport()).thenReturn(reportResponse);

        // CORREÇÃO: jsonPath mapeando as chaves exatas do novo payload do relatório
        mockMvc.perform(get("/projects/report")
                        .with(user(manager))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectCountByStatus.EM_ANDAMENTO").value(5))
                .andExpect(jsonPath("$.totalBudgetByStatus.EM_ANDAMENTO").value(150000.00))
                .andExpect(jsonPath("$.averageClosedProjectDurationInMonths").value(3.5))
                .andExpect(jsonPath("$.totalUniqueMembersAllocated").value(12));
    }

    @Test
    @WithMockUser(username = "joao.employee", roles = "EMPLOYEE")
    void getReport_WhenUserIsNotManager_ShouldReturn401() throws Exception {
        when(userAuthorizationService.isManager(any())).thenReturn(false);

        mockMvc.perform(get("/projects/report")
                        .with(user(employee))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getReport_WhenUnauthenticated_ShouldReturn401() throws Exception {
        mockMvc.perform(get("/projects/report")
                        .with(user(employee))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
}