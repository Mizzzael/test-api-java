package com.example.test_java_api.domains.User.services;

import com.example.test_java_api.domains.User.DTOs.UserFilter;
import com.example.test_java_api.domains.User.enums.UserAssignment;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.domains.User.repositories.UserRepository;
import com.example.test_java_api.infra.exceptions.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User employee1;
    private User employee2;
    private User manager;

    @BeforeEach
    void setUp() {
        employee1 = User.builder()
                .id(1L)
                .name("João Silva")
                .assignment(UserAssignment.EMPLOYEE)
                .totalProjectsIn(1)
                .active(true)
                .createdAt(LocalDate.now())
                .build();

        employee2 = User.builder()
                .id(2L)
                .name("Maria Santos")
                .assignment(UserAssignment.EMPLOYEE)
                .totalProjectsIn(3) // No limite máximo de projetos
                .active(true)
                .createdAt(LocalDate.now())
                .build();

        manager = User.builder()
                .id(3L)
                .name("Carlos Gerente")
                .assignment(UserAssignment.MANAGER)
                .totalProjectsIn(0)
                .active(true)
                .createdAt(LocalDate.now())
                .build();
    }

    // ==========================================
    // getUserById()
    // ==========================================

    @Test
    void getUserById_WhenUserExistsAndActive_ShouldReturnUser() {
        when(userRepository.findByIdAndActive(1L, true)).thenReturn(Optional.of(employee1));

        Optional<User> result = userService.getUserById(1L);

        assertTrue(result.isPresent());
        assertEquals("João Silva", result.get().getName());
    }

    // ==========================================
    // verifyByIdIfMembersCanEnterInAnotherProject()
    // ==========================================

    @Test
    void verifyMembersLimit_WhenListIsEmpty_ShouldThrowBadRequestException() {
        assertThrows(BadRequestException.class, () ->
                userService.verifyByIdIfMembersCanEnterInAnotherProject(Collections.emptyList())
        );
    }

    @Test
    void verifyMembersLimit_WhenMemberHasThreeProjects_ShouldThrowBadRequestException() {
        List<User> list = List.of(employee1, employee2); // employee2 tem 3 projetos

        BadRequestException exception = assertThrows(BadRequestException.class, () ->
                userService.verifyByIdIfMembersCanEnterInAnotherProject(list)
        );
        assertTrue(exception.getMessage().contains("can't enter in another project"));
    }

    @Test
    void verifyMembersLimit_WhenMembersAreValid_ShouldNotThrowException() {
        assertDoesNotThrow(() ->
                userService.verifyByIdIfMembersCanEnterInAnotherProject(List.of(employee1))
        );
    }

    // ==========================================
    // verifyIfUserAssignmentIsValidForBeAMember()
    // ==========================================

    @Test
    void verifyAssignment_WhenUserIsManager_ShouldThrowBadRequestException() {
        List<User> list = List.of(employee1, manager);

        BadRequestException exception = assertThrows(BadRequestException.class, () ->
                userService.verifyIfUserAssignmentIsValidForBeAMember(list)
        );
        assertTrue(exception.getMessage().contains("is a manager"));
    }

    @Test
    void verifyAssignment_WhenAllAreEmployees_ShouldNotThrowException() {
        assertDoesNotThrow(() ->
                userService.verifyIfUserAssignmentIsValidForBeAMember(List.of(employee1))
        );
    }

    // ==========================================
    // recalcTotalProjectFromUsersAdded()
    // ==========================================

    @Test
    void recalcTotalProject_WhenAddition_ShouldIncrementAndSave() {
        userService.recalcTotalProjectFromUsersAdded(List.of(employee1), false);

        assertEquals(2, employee1.getTotalProjectsIn());
        verify(userRepository, times(1)).save(employee1);
    }

    @Test
    void recalcTotalProject_WhenSubtraction_ShouldDecrementAndSave() {
        userService.recalcTotalProjectFromUsersAdded(List.of(employee1), true);

        assertEquals(0, employee1.getTotalProjectsIn());
        verify(userRepository, times(1)).save(employee1);
    }

    // ==========================================
    // updateMembersListToProject()
    // ==========================================

    @Test
    void updateMembers_WhenUsersAreAdded_ShouldValidateAndIncrementProjectCount() {
        List<User> currentUsers = new ArrayList<>(List.of(employee1));
        List<Long> newUsersIds = List.of(1L, 2L); // Adicionando o ID 2

        // employee2 será buscado pois é novo na lista
        when(userRepository.findAllById(List.of(2L))).thenReturn(List.of(employee2));
        // O método no fim recarrega a lista completa atualizada
        when(userRepository.findAllById(newUsersIds)).thenReturn(List.of(employee1, employee2));

        // Mudando temporariamente o total do employee2 para 1 para ele passar nas validações
        employee2.setTotalProjectsIn(1);

        List<User> result = userService.updateMembersListToProject(currentUsers, newUsersIds);

        assertEquals(2, result.size());
        assertEquals(2, employee2.getTotalProjectsIn()); // Teve incremento (+1)
        verify(userRepository).save(employee2);
    }

    @Test
    void updateMembers_WhenUsersAreRemoved_ShouldDecrementProjectCount() {
        List<User> currentUsers = new ArrayList<>(List.of(employee1, employee2));
        List<Long> newUsersIds = List.of(2L); // Removendo o ID 1

        when(userRepository.findAllById(newUsersIds)).thenReturn(List.of(employee2));

        List<User> result = userService.updateMembersListToProject(currentUsers, newUsersIds);

        assertEquals(1, result.size());
        assertEquals(0, employee1.getTotalProjectsIn()); // Teve decremento (-1)
        verify(userRepository).save(employee1);
    }

    @Test
    void updateMembers_WhenNoChanges_ShouldReturnCurrentListImmediately() {
        List<User> currentUsers = List.of(employee1);
        List<Long> newUsersIds = List.of(1L);

        List<User> result = userService.updateMembersListToProject(currentUsers, newUsersIds);

        assertEquals(currentUsers, result);
        verify(userRepository, never()).findAllById(anyList());
    }

    // ==========================================
    // findAll()
    // ==========================================

    @SuppressWarnings("unchecked")
    @Test
    void findAll_ShouldReturnPageOfUsers() {
        UserFilter filter = new UserFilter();
        List<User> userList = List.of(employee1, employee2);
        Pageable pageable = PageRequest.of(0, 10, Sort.by("name").ascending());
        Page<User> mockPage = new PageImpl<>(userList, pageable, userList.size());

        when(userRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(mockPage);

        Page<User> result = userService.findAll(filter, 0, 10, "name", "asc");

        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
        assertEquals("João Silva", result.getContent().get(0).getName());
    }

    // ==========================================
    // deleteMember()
    // ==========================================

    @Test
    void deleteMember_ShouldSetUserActiveToFalseAndSave() {
        assertTrue(employee1.getActive());

        userService.deleteMember(employee1);

        assertFalse(employee1.getActive());
        verify(userRepository, times(1)).save(employee1);
    }
}