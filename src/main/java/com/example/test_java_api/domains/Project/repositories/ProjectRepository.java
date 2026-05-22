package com.example.test_java_api.domains.Project.repositories;

import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.domains.Project.enums.ProjectStatus;
import com.example.test_java_api.domains.Project.models.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long>, JpaSpecificationExecutor<Project> {
    // Quantidade de projetos por status
    @Query("SELECT p.status, COUNT(p) FROM Project p WHERE p.active = true GROUP BY p.status")
    List<Object[]> countByStatus();

    // Total orçado por status
    @Query("SELECT p.status, SUM(p.totalBudget) FROM Project p WHERE p.active = true GROUP BY p.status")
    List<Object[]> sumBudgetByStatus();

    // Projetos encerrados com datas para calcular duração
    @Query("SELECT p FROM Project p WHERE p.status = :status AND p.active = true AND p.actualEndDate IS NOT NULL")
    List<Project> findByStatus(ProjectStatus status);

    // Total de membros únicos alocados
    @Query("SELECT COUNT(DISTINCT m.id) FROM Project p JOIN p.members m WHERE p.active = true AND m.totalProjectsIn > 0")
    Long countUniqueMembersAllocated();
}