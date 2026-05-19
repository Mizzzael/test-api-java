package com.example.test_java_api.domains.Project.repository;

import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.domains.Project.enums.ProjectStatus;
import com.example.test_java_api.domains.Project.models.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Buscar por nome (ignorando maiúsculas/minúsculas)
    List<Project> findByNameContainingIgnoreCase(String name);

    // Buscar por status
    List<Project> findByStatus(ProjectStatus status);

    // Buscar por gerente
    List<Project> findByManager(User manager);

    // Buscar por gerente ID
    List<Project> findByManagerId(Long managerId);

    // Buscar projetos em andamento ou por status específico
    List<Project> findByStatusIn(List<ProjectStatus> statuses);

    // Buscar projetos por período de início
    List<Project> findByStartDateBetween(LocalDate startDate, LocalDate endDate);

    // Buscar projetos com orçamento maior que um valor
    List<Project> findByTotalBudgetGreaterThan(BigDecimal budget);

    // Buscar projetos com orçamento entre dois valores
    List<Project> findByTotalBudgetBetween(BigDecimal min, BigDecimal max);

    // Buscar projetos atrasados (expectedEndDate < hoje e status != CLOSED/CANCELLED)
    @Query("""
            SELECT p FROM Project p
            WHERE p.expectedEndDate < :today
            AND p.status NOT IN :excludedStatuses
            """)
    List<Project> findOverdueProjects(
            @Param("today") LocalDate today,
            @Param("excludedStatuses") List<ProjectStatus> excludedStatuses
    );

    // Buscar projetos de um membro específico
    @Query("SELECT p FROM Project p JOIN p.members m WHERE m.id = :memberId")
    List<Project> findAllByMemberId(@Param("memberId") Long memberId);

    // Buscar projetos por status e gerente
    List<Project> findByStatusAndManagerId(ProjectStatus status, Long managerId);

    // Contar projetos por status
    Long countByStatus(ProjectStatus status);

    // Verificar se membro já está no projeto
    @Query("SELECT COUNT(m) > 0 FROM Project p JOIN p.members m WHERE p.id = :projectId AND m.id = :memberId")
    boolean existsMemberInProject(@Param("projectId") Long projectId, @Param("memberId") Long memberId);
}