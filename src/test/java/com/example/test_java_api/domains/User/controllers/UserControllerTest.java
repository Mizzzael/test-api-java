package com.example.test_java_api.domains.User.controllers;

import com.example.test_java_api.domains.User.DTOs.UserFilter;
import com.example.test_java_api.domains.User.DTOs.UserResponse;
import com.example.test_java_api.domains.User.enums.UserAssignment;
import com.example.test_java_api.domains.User.mappers.UserModelMapper;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.domains.User.services.UserService;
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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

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
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserModelMapper userModelMapper;

    @MockitoBean(name = "userAuthorizationService")
    private UserAuthorizationService userAuthorizationService;

    private User mockUser;
    private UserResponse userResponse;
    private User manager;
    private User employee;

    @BeforeEach
    void setUp() {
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

        mockUser = User.builder()
                .id(1L)
                .name("Carlos Silva")
                .username("carlos.manager")
                .assignment(UserAssignment.MANAGER)
                .active(true)
                .build();

        userResponse = new UserResponse();
        userResponse.setId(1L);
        userResponse.setName("Carlos Silva");
        userResponse.setUsername("carlos.manager");
        userResponse.setAssignment(UserAssignment.MANAGER.getDescription());
    }

    // ==========================================
    // GET /profile/me
    // ==========================================

    @Test
    @WithMockUser
    void getMe_WhenAuthenticated_ShouldReturn200AndProfileData() throws Exception {
        // Mock do mapeamento da entidade para o DTO de resposta
        when(userModelMapper.toResponse(any(User.class))).thenReturn(userResponse);

        // Criamos o token de autenticação contendo o seu objeto User customizado no principal
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(mockUser, null, List.of());

        mockMvc.perform(get("/profile/me")
                        .with(user(mockUser))
                        .principal(authentication) // Alimenta o @AuthenticationPrincipal do Controller
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Carlos Silva"))
                .andExpect(jsonPath("$.username").value("carlos.manager"));
    }

    @Test
    void getMe_WhenUnauthenticated_ShouldReturn401() throws Exception {
        mockMvc.perform(get("/profile/me")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    // ==========================================
    // GET /profile/users (getAll)
    // ==========================================

    @Test
    @WithMockUser(username = "carlos.manager", roles = "MANAGER")
    void getAll_WhenUserIsManager_ShouldReturn200AndPage() throws Exception {
        // Mock da service de segurança permitindo o acesso
        when(userAuthorizationService.isManager(any())).thenReturn(true);

        Page<User> mockPageEntities = new PageImpl<>(List.of(mockUser));
        when(userService.findAll(any(UserFilter.class), anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(mockPageEntities);

        Page<UserResponse> mockPageResponse = new PageImpl<>(List.of(userResponse), PageRequest.of(0, 10), 1);
        when(userModelMapper.toPageResponse(any(Page.class))).thenReturn(mockPageResponse);

        mockMvc.perform(get("/profile/users")
                        .with(user(mockUser))
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "createdAt")
                        .param("sortDir", "desc")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].name").value("Carlos Silva"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @WithMockUser(username = "joao.employee", roles = "EMPLOYEE")
    void getAll_WhenUserIsNotManager_ShouldReturn401() throws Exception {
        // Bloqueia o acesso na camada de segurança customizada
        when(userAuthorizationService.isManager(any())).thenReturn(false);

        mockMvc.perform(get("/profile/users")
                        .with(user(employee))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getAll_WhenUnauthenticated_ShouldReturn401() throws Exception {
        mockMvc.perform(get("/profile/users")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
}