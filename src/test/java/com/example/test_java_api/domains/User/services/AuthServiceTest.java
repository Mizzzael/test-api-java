package com.example.test_java_api.domains.User.services;

import com.example.test_java_api.domains.User.DTOs.LoginRequest;
import com.example.test_java_api.domains.User.DTOs.LoginResponse;
import com.example.test_java_api.domains.User.DTOs.NewMember;
import com.example.test_java_api.domains.User.enums.UserAssignment;
import com.example.test_java_api.domains.User.mappers.UserModelMapper;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.domains.User.repositories.UserRepository;
import com.example.test_java_api.infra.services.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;
    @Mock
    private UserModelMapper userModelMapper;

    @InjectMocks
    private AuthService authService;

    private User activeUser;
    private LoginRequest loginRequest;
    private NewMember newMemberDto;
    private final String mockToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.mockToken";

    @BeforeEach
    void setUp() {
        activeUser = User.builder()
                .id(1L)
                .name("Carlos Teste")
                .username("carlos.auth")
                .password("encrypted_password")
                .assignment(UserAssignment.EMPLOYEE)
                .active(true)
                .build();

        loginRequest = new LoginRequest("carlos.auth", "raw_password");

        newMemberDto = new NewMember();
        newMemberDto.setName("Carlos Teste");
        newMemberDto.setUsername("carlos.auth");
        newMemberDto.setPassword("raw_password");
    }

    // ==========================================
    // login()
    // ==========================================

    @Test
    void login_WithValidCredentials_ShouldReturnLoginResponseWithToken() {
        // 1. Mock do AuthenticationManager (passar sem estourar exceção simula sucesso na senha)
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(null);

        // 2. Mock do UserRepository encontrando o usuário ativo
        when(userRepository.findByUsernameAndActive(loginRequest.getUsername(), true))
                .thenReturn(Optional.of(activeUser));

        // 3. Mock da geração do JWT
        when(jwtService.generateToken(activeUser)).thenReturn(mockToken);

        // Execução
        LoginResponse response = authService.login(loginRequest);

        // Validações
        assertNotNull(response);
        assertEquals(mockToken, response.getToken());

        // Verificações de comportamento
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, times(1)).findByUsernameAndActive(loginRequest.getUsername(), true);
        verify(jwtService, times(1)).generateToken(activeUser);
    }

    @Test
    void login_WhenAuthenticationManagerFails_ShouldThrowException() {
        // Simula o AuthenticationManager rejeitando o usuário/senha antes de buscar no banco
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        // Valida que a exceção sobe direto e interrompe o fluxo
        assertThrows(BadCredentialsException.class, () -> authService.login(loginRequest));

        // Garante que o banco e o JWT sequer foram acionados por segurança
        verify(userRepository, never()).findByUsernameAndActive(anyString(), anyBoolean());
        verify(jwtService, never()).generateToken(any(User.class));
    }

    @Test
    void login_WhenUserNotFoundInDatabaseAfterAuth_ShouldThrowBadCredentialsException() {
        // Simula sucesso no manager, mas por algum motivo o usuário sumiu do banco ou ficou inativo
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(null);
        when(userRepository.findByUsernameAndActive(loginRequest.getUsername(), true))
                .thenReturn(Optional.empty());

        // Execução e validação da exceção
        BadCredentialsException exception = assertThrows(BadCredentialsException.class, () ->
                authService.login(loginRequest)
        );

        assertEquals("User not found", exception.getMessage());
        verify(jwtService, never()).generateToken(any(User.class));
    }

    // ==========================================
    // register()
    // ==========================================

    @Test
    void register_WithValidData_ShouldEncryptPasswordAndSaveUser() {
        String rawPassword = newMemberDto.getPassword();
        String expectedEncryptedPassword = "encrypted_by_mock";

        // 1. Mock do codificador de senha
        when(passwordEncoder.encode(rawPassword)).thenReturn(expectedEncryptedPassword);

        // 2. Mock do Mapstruct/Mapper transformando o DTO em Entidade
        when(userModelMapper.ToMember(newMemberDto)).thenReturn(activeUser);

        // 3. Mock do salvamento no banco de dados
        when(userRepository.save(activeUser)).thenReturn(activeUser);

        // Execução
        User result = authService.register(newMemberDto);

        // Validações
        assertNotNull(result);
        assertEquals(expectedEncryptedPassword, newMemberDto.getPassword()); // Valida se alterou no DTO
        assertEquals(activeUser, result);

        // Verifica o fluxo sequencial correto
        verify(passwordEncoder, times(1)).encode(rawPassword);
        verify(userModelMapper, times(1)).ToMember(newMemberDto);
        verify(userRepository, times(1)).save(activeUser);
    }
}