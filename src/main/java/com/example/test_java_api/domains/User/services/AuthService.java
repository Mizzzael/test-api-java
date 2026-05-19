package com.example.test_java_api.domains.User.services;

import com.example.test_java_api.domains.User.DTOs.LoginRequest;
import com.example.test_java_api.domains.User.DTOs.LoginResponse;
import com.example.test_java_api.domains.User.DTOs.NewMember;
import com.example.test_java_api.domains.User.mappers.NewMemberToUserModel;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.domains.User.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final NewMemberToUserModel newMemberToUserModel;

    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return new LoginResponse(user.getUsername());
    }

    public User register(NewMember member) {
        String encryptPassword = passwordEncoder.encode(member.getPassword());
        member.setPassword(encryptPassword);

        User newUser = newMemberToUserModel.ToMember(member);

        return userRepository.save(newUser);
    }
}