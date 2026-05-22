package com.example.test_java_api.domains.User.services;

import com.example.test_java_api.domains.User.DTOs.UserFilter;
import com.example.test_java_api.domains.User.enums.UserAssignment;
import com.example.test_java_api.domains.User.models.User;
import com.example.test_java_api.domains.User.repositories.UserRepository;
import com.example.test_java_api.domains.User.specifications.UserSpecification;
import com.example.test_java_api.infra.exceptions.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public Optional<User> getUserById(Long id) {
        return userRepository.findByIdAndActive(id, true);
    }

    public void verifyByIdIfMembersCanEnterInAnotherProject(List<User> usersList) {
        if (usersList.isEmpty()) {
            throw new BadRequestException("The new members are invalids");
        }

        usersList.forEach((user) -> {
            if (user.getTotalProjectsIn().equals(3)) {
                throw new BadRequestException(String.format("The member %s can't enter in another project.", user.getName()));
            }
        });
    }

    public void verifyIfUserAssignmentIsValidForBeAMember(List<User> usersList) {
        if (usersList.isEmpty()) {
            return;
        }
        usersList.forEach((user) -> {
            if (!user.getAssignment().equals(UserAssignment.EMPLOYEE)) {
                throw new BadRequestException(String.format("User %s is a manager!", user.getName()));
            }
        });
    }

    public void recalcTotalProjectFromUsersAdded(List<User> users, boolean subtraction) {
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
            List<User> users = userRepository.findAllById(usersAdded);
            verifyIfUserAssignmentIsValidForBeAMember(users);
            verifyByIdIfMembersCanEnterInAnotherProject(users);
            recalcTotalProjectFromUsersAdded(users, false);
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

    public Page<User> findAll(UserFilter filter, int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return userRepository.findAll(
                UserSpecification.withFilters(filter),
                pageable
        );
    }

    public void deleteMember(User user) {
        user.setActive(false);
        userRepository.save(user);
    }
}
