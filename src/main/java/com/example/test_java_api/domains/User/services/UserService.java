package com.example.test_java_api.domains.User.services;

import com.example.test_java_api.domains.User.DTOs.NewMember;
import com.example.test_java_api.domains.User.mappers.NewMemberToUserModel;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.domains.User.repositories.UserRepository;
import com.example.test_java_api.domains.Project.enums.ProjectStatus;
import com.example.test_java_api.infra.exceptions.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final NewMemberToUserModel newMemberToUserModel;

    public Optional<User> getUserById(Long id) {
        return userRepository.findByIdAndActive(id, true);
    }

    public User updateMember(User user) {
        return userRepository.save(user);
    }

    public Integer getTotalProjectOfMember(User user) {
        Long memberId = user.getId();
        Long total = userRepository.countByMembersIdAndStatusNot(memberId, ProjectStatus.CANCELLED);
        return total.intValue();
    }

    public void verifyByIdIfMembersCanEnterInAnotherProject(List<Long> users) {
        List<User> usersList = userRepository.findAllById(users);
        if (usersList.isEmpty()) {
            throw new BadRequestException("The new members are invalids");
        }

        usersList.forEach((user) -> {
            if (user.getTotalProjectsIn().equals(3)) {
                throw new BadRequestException(String.format("The member %s can't enter in another project.", user.getName()));
            }
        });

        recalcTotalProjectFromUsersAdded(usersList, false);
    }

    private void recalcTotalProjectFromUsersAdded(List<User> users, boolean subtraction) {
        users.forEach((user) -> {
            if (user.getActive()) {
                int newTotal;
                if (subtraction) {
                    newTotal = user.getTotalProjectsIn() - 1;
                } else {
                    newTotal = user.getTotalProjectsIn() + 1;
                }
                user.setTotalProjectsIn(newTotal);
                userRepository.save(user);
            }
        });
    }

    public List<User> updateMembersListToProject(List<User> currentUsers, List<Long> newUsers) {
        List<Long> currentUsersIds = currentUsers.stream().map(User::getId).toList();
        List<Long> usersAdded = newUsers.stream().filter((id) -> !currentUsersIds.contains(id)).toList();
        if (!usersAdded.isEmpty()) {
            verifyByIdIfMembersCanEnterInAnotherProject(usersAdded);
        }

        List<User> usersRemoved = currentUsers.stream().filter((user) -> !newUsers.contains(user.getId())).toList();
        if (!usersRemoved.isEmpty()) {
            recalcTotalProjectFromUsersAdded(usersRemoved, true);
        }

        if (usersAdded.isEmpty() && usersRemoved.isEmpty()) {
            return currentUsers;
        }

        return userRepository.findAllById(newUsers);
    }

    public void deleteMember(User user) {
        user.setActive(false);
        userRepository.save(user);
    }
}
