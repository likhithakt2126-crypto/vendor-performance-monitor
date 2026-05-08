package com.example.demo.controller;

import com.example.demo.dto.TaskRequest;
import com.example.demo.entity.Task;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.UserPrincipal;
import com.example.demo.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;
    private final UserRepository userRepository;

    public TaskController(TaskService taskService, UserRepository userRepository) {
        this.taskService = taskService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<Task>> getMyTasks(@AuthenticationPrincipal UserPrincipal currentUser) {
        return userRepository.findById(currentUser.getId())
                .map(taskService::findTasksForUser)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Task> createTask(@AuthenticationPrincipal UserPrincipal currentUser,
                                           @Valid @RequestBody TaskRequest request) {
        return userRepository.findById(currentUser.getId())
                .map(owner -> {
                    Task task = new Task(request.getTitle(), request.getDescription(), owner);
                    return ResponseEntity.ok(taskService.createTask(task));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
