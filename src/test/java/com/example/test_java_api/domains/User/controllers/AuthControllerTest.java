package com.example.test_java_api.domains.User.controllers;

import com.example.test_java_api.domains.User.DTOs.LoginRequest;
import com.example.test_java_api.domains.User.DTOs.LoginResponse;
import com.example.test_java_api.domains.User.DTOs.NewMember;
import com.example.test_java_api.domains.User.enums.UserAssignment;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.domains.User.services.AuthService;
import com.example.test_java_api.infra.services.UserAuthorizationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private AuthService authService;

    @MockitoBean(name = "userAuthorizationService")
    private UserAuthorizationService userAuthorizationService;

    private LoginRequest loginRequest;
    private LoginResponse loginResponse;
    private NewMember newMemberDto;
    private User mockUser;
    private User employee;

    @BeforeEach
    void setUp() {
        loginRequest = new LoginRequest("carlos.manager", "password123");
        loginResponse = new LoginResponse("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.mockToken");

        mockUser = User.builder()
                .id(1L)
                .name("Carlos Silva")
                .username("carlos.manager")
                .assignment(UserAssignment.MANAGER)
                .active(true)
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

        newMemberDto = new NewMember();
        newMemberDto.setName(mockUser.getName());
        newMemberDto.setUsername(mockUser.getUsername());
        newMemberDto.setPassword("senhaSegura123");
    }

    // ==========================================
    // POST /login
    // ==========================================

    @Test
    void login_WithValidCredentials_ShouldReturn200AndToken() throws Exception {
        // Configura o comportamento da service ao autenticar com sucesso
        when(authService.login(any(LoginRequest.class))).thenReturn(loginResponse);

        mockMvc.perform(post("/login")
                        .with(csrf()) // Mantém a validação segura mesmo em rotas públicas
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.mockToken"));
    }

    @Test
    void login_WithInvalidCredentials_ShouldReturn401FromServiceException() throws Exception {
        // Simula a falha de credenciais lançada dentro da service
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new BadCredentialsException("User not found"));

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                // Nota: O seu GlobalExceptionHandler intercepta essa exceção e deve retornar 401 ou 403 dependendo da sua regra.
                // Ajuste conforme o comportamento real esperado pelo seu handler para BadCredentialsException.
                .andExpect(status().isUnauthorized());
    }

    // ==========================================
    // POST /register
    // ==========================================

    @Test
    @WithMockUser(username = "carlos.manager", roles = "MANAGER")
    void register_WhenUserIsManager_ShouldReturn201Created() throws Exception {
        // Configura o mock da service de segurança permitindo o acesso
        when(userAuthorizationService.isManager(any())).thenReturn(true);
        when(authService.register(any(NewMember.class))).thenReturn(new User());

        mockMvc.perform(post("/register")
                        .with(user(mockUser))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newMemberDto)))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(username = "joao.employee", roles = "EMPLOYEE")
    void register_WhenUserIsNotManager_ShouldReturn401Forbidden() throws Exception {
        // Bloqueia o acesso simulando que o usuário não é um gerente
        when(userAuthorizationService.isManager(any())).thenReturn(false);

        mockMvc.perform(post("/register")
                        .with(user(employee))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newMemberDto)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void register_WhenUnauthenticated_ShouldReturn401Unauthorized() throws Exception {
        // Se a requisição vem sem token, ela é barrada pelo filtro de segurança
        // e responde 401 graças ao CustomAuthenticationEntryPoint configurado
        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newMemberDto)))
                .andExpect(status().isUnauthorized());
    }
}