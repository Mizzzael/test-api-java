package com.example.test_java_api.infra.services;

import com.example.test_java_api.domains.User.enums.UserAssignment;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.infra.exceptions.UnauthorizedException;
import org.hibernate.LazyInitializationException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service("userAuthorizationService")
public class UserAuthorizationService {
    public boolean isManager(Authentication authentication) {
        try {
            if (authentication == null || !authentication.isAuthenticated()
                    || authentication instanceof AnonymousAuthenticationToken) {
                return false;
            }

            User user = (User) authentication.getPrincipal();
            if (user == null) {
                throw new UnauthorizedException("User not found!");
            }
            return user.getAssignment().equals(UserAssignment.MANAGER);
        } catch (Exception e) {
            return false;
        }
    }
}
