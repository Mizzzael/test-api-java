package com.example.test_java_api.domains.User.DTOs;

import com.example.test_java_api.domains.User.enums.UserAssignment;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class UserFilter {
    private String name;
    private String username;
    private UserAssignment assignment;
    private Boolean active;
    private Integer totalProjectsIn;
}