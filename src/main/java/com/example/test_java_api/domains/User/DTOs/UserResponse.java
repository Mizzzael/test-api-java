package com.example.test_java_api.domains.User.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class UserResponse {
    private Long id;
    private String name;
    private String username;
    private String assignment;
}
