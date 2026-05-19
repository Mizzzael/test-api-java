package com.example.test_java_api.domains.Project.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.example.test_java_api.domains.Project.repository.ProjectRepository;

@Service
@RequiredArgsConstructor
public class ProjectService {
    private final ProjectRepository projectRepository;
}
