package com.example.test_java_api.domains.User.mappers;

import com.example.test_java_api.domains.User.DTOs.NewMember;
import com.example.test_java_api.domains.User.enums.UserAssignment;
import com.example.test_java_api.domains.User.models.User;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class NewMemberToUserModel {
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
}
