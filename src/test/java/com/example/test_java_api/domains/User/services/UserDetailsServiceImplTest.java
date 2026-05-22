package com.example.test_java_api.domains.User.services;

import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.domains.User.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    private User activeUser;
    private final String username = "carlos.manager";

    @BeforeEach
    void setUp() {
        // Criando a sua entidade customizada de usuário
        activeUser = User.builder()
                .id(1L)
                .name("Carlos Manager")
                .username(username)
                .active(true)
                .build();
    }

    @Test
    void loadUserByUsername_WhenUserExistsAndIsActive_ShouldReturnUserDetails() {
        // Configura o mock do repositório para retornar o usuário ativo
        when(userRepository.findByUsernameAndActive(username, true))
                .thenReturn(Optional.of(activeUser));

        // Executa o método da service
        UserDetails result = userDetailsService.loadUserByUsername(username);

        // Validações
        assertNotNull(result);
        assertEquals(username, result.getUsername());

        // Garante que o repositório foi chamado com os parâmetros corretos
        verify(userRepository, times(1)).findByUsernameAndActive(username, true);
    }

    @Test
    void loadUserByUsername_WhenUserDoesNotExistOrIsInactive_ShouldThrowUsernameNotFoundException() {
        // Configura o mock do repositório para simular que não encontrou o registro ativo
        when(userRepository.findByUsernameAndActive(username, true))
                .thenReturn(Optional.empty());

        // Valida se a exceção correta do Spring Security é lançada
        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () ->
                userDetailsService.loadUserByUsername(username)
        );

        // Valida se a mensagem de erro contém o texto esperado
        assertTrue(exception.getMessage().contains("User not found: " + username));

        // Garante que o repositório foi consultado antes de estourar a exceção
        verify(userRepository, times(1)).findByUsernameAndActive(username, true);
    }
}