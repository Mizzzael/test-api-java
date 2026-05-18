package com.example.test_java_api.domains.Member.model;

import com.example.test_java_api.domains.Member.enums.MemberAssignment;
import com.example.test_java_api.domains.Project.model.Project;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "members")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Column(nullable = false, length = 100)
    private String name;

    @NotNull(message = "Assignment is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MemberAssignment Assignment;

    @NotNull(message = "Total Projects In is required")
    @Min(value = 0, message = "Status must be >= 0")
    @Max(value = 3, message = "Status must be <= 3")
    @Column(nullable = false)
    private Integer TotalProjectsIn;

    @ManyToMany(mappedBy = "members", fetch = FetchType.LAZY)
    private List<Project> projects = new ArrayList<>();

    @Column(nullable = false)
    private LocalDate createdAt;

    @Column(nullable = false)
    private LocalDate updatedAt;
}
