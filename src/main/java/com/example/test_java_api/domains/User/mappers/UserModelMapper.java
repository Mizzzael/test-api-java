package com.example.test_java_api.domains.User.mappers;

import com.example.test_java_api.domains.User.DTOs.NewMember;
import com.example.test_java_api.domains.User.DTOs.UserResponse;
import com.example.test_java_api.domains.User.enums.UserAssignment;
import com.example.test_java_api.domains.User.models.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class UserModelMapper {
    public User ToMember(NewMember newMember) {
        return User.builder()
                .name(newMember.getName())
                .username(newMember.getUsername())
                .password(newMember.getPassword())
                .assignment(UserAssignment.fromCode(newMember.getAssigment()))
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .totalProjectsIn(0)
                .active(true)
                .build();
    }

    public UserResponse toResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setUsername(user.getUsername());
        response.setAssignment(user.getAssignment().getDescription());
        return response;
    }

    public Page<UserResponse> toPageResponse(Page<User> users) {
        List<UserResponse> usersList = users.getContent().stream().map(this::toResponse).toList();
        return new PageImpl<>(usersList, users.getPageable(), usersList.size());
    }

}
