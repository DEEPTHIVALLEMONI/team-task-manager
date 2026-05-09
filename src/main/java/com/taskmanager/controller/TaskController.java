package com.taskmanager.controller;

import com.taskmanager.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class TaskController {

    @Autowired private TaskService taskService;

    @PostMapping
    public ResponseEntity<?> createTask(@RequestBody Map<String, Object> body) {
        Long assignedTo = body.get("assignedToId") != null && !body.get("assignedToId").toString().isEmpty() ?
                Long.parseLong(body.get("assignedToId").toString()) : null;
        return ResponseEntity.ok(taskService.createTask(
                (String) body.get("title"),
                (String) body.get("description"),
                (String) body.getOrDefault("status", "TODO"),
                (String) body.get("dueDate"),
                assignedTo,
                Long.parseLong(body.get("projectId").toString())));
    }

    @GetMapping
    public ResponseEntity<?> getAllTasks() {
        return ResponseEntity.ok(taskService.getAllTasks());
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<?> getByProject(@PathVariable Long projectId) {
        return ResponseEntity.ok(taskService.getTasksByProject(projectId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(taskService.getTasksByUser(userId));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id,
                                          @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(taskService.updateStatus(id, body.get("status")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok(Map.of("message", "Task deleted"));
    }
}
