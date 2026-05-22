package com.example.test_java_api.domains.User.specifications;

import com.example.test_java_api.domains.User.DTOs.UserFilter;
import com.example.test_java_api.domains.User.models.User;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class UserSpecification {

    public static Specification<User> withFilters(UserFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getName() != null && !filter.getName().isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("name")),
                        "%" + filter.getName().toLowerCase() + "%"
                ));
            }

            if (filter.getUsername() != null && !filter.getUsername().isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("username")),
                        "%" + filter.getUsername().toLowerCase() + "%"
                ));
            }

            if (filter.getAssignment() != null) {
                predicates.add(cb.equal(root.get("assignment"), filter.getAssignment()));
            }

            if (filter.getActive() != null) {
                predicates.add(cb.equal(root.get("active"), filter.getActive()));
            }

            if (filter.getTotalProjectsIn() != null) {
                predicates.add(cb.equal(root.get("totalProjectsIn"), filter.getTotalProjectsIn()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}