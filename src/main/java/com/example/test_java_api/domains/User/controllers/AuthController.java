package com.example.test_java_api.domains.User.controllers;

import com.example.test_java_api.domains.User.DTOs.LoginRequest;
import com.example.test_java_api.domains.User.DTOs.LoginResponse;
import com.example.test_java_api.domains.User.DTOs.NewMember;
import com.example.test_java_api.domains.User.services.AuthService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Controller
@AllArgsConstructor
public class AuthController {
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestBody NewMember request) {
        authService.register(request);
        return ResponseEntity.status(201).build();
    }
}
