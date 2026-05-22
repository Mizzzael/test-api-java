package com.example.test_java_api.domains.User.services;

import com.example.test_java_api.domains.User.DTOs.LoginRequest;
import com.example.test_java_api.domains.User.DTOs.LoginResponse;
import com.example.test_java_api.domains.User.DTOs.NewMember;
import com.example.test_java_api.domains.User.mappers.UserModelMapper;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.domains.User.repositories.UserRepository;
import com.example.test_java_api.infra.services.JwtService;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserModelMapper userModelMapper;

    public LoginResponse login(LoginRequest request) {

        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getUsername(),
                request.getPassword()
            )
        );

        User user = userRepository.findByUsernameAndActive(request.getUsername(), true)
            .orElseThrow(() -> new BadCredentialsException("User not found"));

        String token = jwtService.generateToken(user);

        return new LoginResponse(token);
    }

    public User register(NewMember member) {
        String encryptPassword = passwordEncoder.encode(member.getPassword());
        member.setPassword(encryptPassword);

        User newUser = userModelMapper.ToMember(member);

        return userRepository.save(newUser);
    }
}