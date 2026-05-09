package com.taskmanager.service;

import com.taskmanager.entity.Project;
import com.taskmanager.entity.User;
import com.taskmanager.repository.ProjectRepository;
import com.taskmanager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ProjectService {

    @Autowired private ProjectRepository projectRepository;
    @Autowired private UserRepository userRepository;

    public Project createProject(String name, String description, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Project project = Project.builder()
                .name(name).description(description).createdBy(user).build();
        return projectRepository.save(project);
    }

    public List<Project> getAllProjects() { return projectRepository.findAll(); }

    public Optional<Project> getProjectById(Long id) { return projectRepository.findById(id); }

    public void deleteProject(Long id) { projectRepository.deleteById(id); }
}
