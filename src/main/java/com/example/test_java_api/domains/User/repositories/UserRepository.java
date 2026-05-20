package com.example.test_java_api.domains.User.repositories;

import com.example.test_java_api.domains.User.enums.UserAssignment;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.domains.Project.enums.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Buscar por nome (ignorando maiúsculas/minúsculas)
    List<User> findByNameContainingIgnoreCase(String name);

    Optional<User> findByUsername(String username);

    Optional<User> findByNameAndActive(String name, Boolean active);

    Optional<User> findByIdAndActive(long id, boolean active);

    // Buscar por assignment (EMPLOYEE / MANAGER)
    List<User> findByAssignment(UserAssignment assignment);

    // Buscar todos os gerentes
    default List<User> findAllManagers() {
        return findByAssignment(UserAssignment.MANAGER);
    }

    // Buscar todos os funcionários
    default List<User> findAllEmployees() {
        return findByAssignment(UserAssignment.EMPLOYEE);
    }

    Long countByMembersIdAndStatusNot(Long memberId, ProjectStatus status);

    // Buscar por nome e assignment
    List<User> findByNameContainingIgnoreCaseAndAssignment(String name, UserAssignment assignment);

    // Buscar membros com vagas disponíveis (totalProjectsIn < 3)
    List<User> findByTotalProjectsInLessThan(Integer total);

    // Buscar membros associados a um projeto
    @Query("SELECT m FROM User m JOIN m.projects p WHERE p.id = :projectId")
    List<User> findAllByProjectId(@Param("projectId") Long projectId);
}