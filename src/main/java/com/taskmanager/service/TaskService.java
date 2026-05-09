package com.taskmanager.service;

import com.taskmanager.entity.*;
import com.taskmanager.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;

@Service
public class TaskService {

    @Autowired private TaskRepository taskRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private ProjectRepository projectRepository;

    public Task createTask(String title, String description, String status,
                           String dueDate, Long assignedToId, Long projectId) {
        User assignedTo = assignedToId != null ?
                userRepository.findById(assignedToId).orElse(null) : null;
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        Task task = Task.builder()
                .title(title).description(description)
                .status(Task.Status.valueOf(status.toUpperCase()))
                .dueDate(dueDate != null && !dueDate.isEmpty() ? LocalDate.parse(dueDate) : null)
                .assignedTo(assignedTo).project(project).build();
        return taskRepository.save(task);
    }

    public List<Task> getAllTasks() { return taskRepository.findAll(); }

    public List<Task> getTasksByProject(Long projectId) {
        return taskRepository.findByProjectId(projectId);
    }

    public List<Task> getTasksByUser(Long userId) {
        return taskRepository.findByAssignedToId(userId);
    }

    public Task updateStatus(Long id, String status) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        task.setStatus(Task.Status.valueOf(status.toUpperCase()));
        return taskRepository.save(task);
    }

    public void deleteTask(Long id) { taskRepository.deleteById(id); }

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", taskRepository.count());
        stats.put("todo", taskRepository.countByStatus(Task.Status.TODO));
        stats.put("inProgress", taskRepository.countByStatus(Task.Status.IN_PROGRESS));
        stats.put("done", taskRepository.countByStatus(Task.Status.DONE));
        stats.put("projects", projectRepository.count());
        stats.put("members", userRepository.count());
        List<Task> overdue = taskRepository.findAll().stream()
                .filter(t -> t.getDueDate() != null
                        && t.getDueDate().isBefore(LocalDate.now())
                        && t.getStatus() != Task.Status.DONE)
                .toList();
        stats.put("overdue", overdue.size());
        return stats;
    }
}
