package com.example.test_java_api.domains.User.services;

import com.example.test_java_api.domains.User.DTOs.NewMember;
import com.example.test_java_api.domains.User.mappers.NewMemberToUserModel;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.domains.User.repositories.UserRepository;
import com.example.test_java_api.domains.Project.enums.ProjectStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final NewMemberToUserModel newMemberToUserModel;

    public Optional<User> getMemberById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> getMemberByName(String name) {
        return userRepository.findByNameAndActive(name, true);
    }

    public User updateMember(User user) {
        return userRepository.save(user);
    }

    public Integer getTotalProjectOfMember(User user) {
        Long memberId = user.getId();
        Long total = userRepository.countByMembersIdAndStatusNot(memberId, ProjectStatus.CANCELLED);
        return total.intValue();
    }

    public void deleteMember(User user) {
        user.setActive(false);
        userRepository.save(user);
    }
}
