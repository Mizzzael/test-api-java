package com.example.test_java_api.domains.User.repositories;

import com.example.test_java_api.domains.User.enums.UserAssignment;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.domains.Project.enums.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    // Buscar por nome (ignorando maiúsculas/minúsculas)
    List<User> findByNameContainingIgnoreCase(String name);

    Optional<User> findByUsernameAndActive(String username, Boolean active);

    Optional<User> findByNameAndActive(String name, Boolean active);

    Optional<User> findByIdAndActive(long id, boolean active);

    List<User> findByAssignment(UserAssignment assignment);
}
