package com.example.demo.service;

import com.example.demo.entity.Role;
import com.example.demo.entity.Task;
import com.example.demo.entity.User;
import com.example.demo.repository.TaskRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      TaskRepository taskRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            User admin = new User("admin", "admin@example.com", passwordEncoder.encode("admin123"), Role.ROLE_ADMIN);
            User user = new User("user", "user@example.com", passwordEncoder.encode("user123"), Role.ROLE_USER);
            userRepository.saveAll(List.of(admin, user));

            taskRepository.saveAll(List.of(
                    new Task("Prepare Demo Day slides", "Finalize architecture and JWT flow slides.", admin),
                    new Task("Review service layer", "Verify the service layer handles business logic cleanly.", user)
            ));
        }
    }
}
