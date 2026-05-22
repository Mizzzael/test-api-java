package com.example.test_java_api.domains.Project.DTOs;

import com.example.test_java_api.domains.User.DTOs.UserResponse;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProjectResponse {
    private Long id;
    private String name;
    private String description;
    private String startDate;
    private String expectedEndDate;
    private String actualEndDate;
    private BigDecimal totalBudget;
    private UserResponse manager;
    private List<UserResponse> members;
    private String status;
    private String risk;
}
