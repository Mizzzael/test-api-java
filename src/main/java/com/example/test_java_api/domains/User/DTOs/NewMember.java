package com.example.test_java_api.domains.User.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class NewMember {
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    private String name;

    @NotBlank(message = "Username is required")
    @Size(min = 2, max = 100)
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 12, max = 100)
    private String password;

    @NotBlank(message = "Assigment is required")
    @Size(max = 1)
    private Integer assigment;
}
