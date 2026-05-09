package com.taskmanager.service;

import com.taskmanager.entity.User;
import com.taskmanager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class UserService {

    @Autowired private UserRepository repository;

    public Map<String, Object> signup(String name, String email, String password, String role) {
        Map<String, Object> response = new HashMap<>();
        if (repository.existsByEmail(email)) {
            response.put("success", false);
            response.put("message", "Email already exists!");
            return response;
        }
        User user = User.builder()
                .name(name).email(email).password(password)
                .role(User.Role.valueOf(role.toUpperCase()))
                .build();
        User saved = repository.save(user);
        response.put("success", true);
        response.put("message", "Signup successful!");
        response.put("user", Map.of("id", saved.getId(), "name", saved.getName(),
                "email", saved.getEmail(), "role", saved.getRole()));
        return response;
    }

    public Map<String, Object> login(String email, String password) {
        Map<String, Object> response = new HashMap<>();
        Optional<User> userOpt = repository.findByEmail(email);
        if (userOpt.isEmpty() || !userOpt.get().getPassword().equals(password)) {
            response.put("success", false);
            response.put("message", "Invalid email or password!");
            return response;
        }
        User user = userOpt.get();
        response.put("success", true);
        response.put("message", "Login successful!");
        response.put("user", Map.of("id", user.getId(), "name", user.getName(),
                "email", user.getEmail(), "role", user.getRole()));
        return response;
    }

    public List<User> getAllUsers() { return repository.findAll(); }
}
