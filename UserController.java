package com.example.employeeapp.controller;

import com.example.employeeapp.model.User;
import com.example.employeeapp.payload.LoginRequest;
import com.example.employeeapp.payload.RegisterRequest;
import com.example.employeeapp.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;


    public UserController(UserRepository userRepository, PasswordEncoder encoder) {
        this.userRepository = userRepository;
        this.encoder = encoder;
    }

    // -------------------- REGISTER --------------------
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {

        // Check password confirm
        if (!req.password.equals(req.confirmPassword)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Passwords do not match"));
        }

        // Check duplicate (same name + dob)
        Optional<User> exists = userRepository.findByName(req.name);
        if (exists.isPresent() && exists.get().getDob().equals(req.dob)) {
            return ResponseEntity.badRequest().body(Map.of("error", "User already exists"));
        }

        // Create new user
        User user = new User();
        user.setName(req.name);
        user.setDob(req.dob);
        user.setRole(req.role);
        user.setPasswordHash(encoder.encode(req.password));

        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "name", user.getName(),
                "dob", user.getDob(),
                "role", user.getRole()
        ));
    }

    // -------------------- LOGIN --------------------
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {

        Optional<User> userOpt = userRepository.findByName(req.name);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        }

        User user = userOpt.get();

        if (!encoder.matches(req.password, user.getPasswordHash())) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        }

        Map<String, Object> res = new HashMap<>();
        res.put("id", user.getId());
        res.put("name", user.getName());
        res.put("dob", user.getDob());
        res.put("role", user.getRole());

        return ResponseEntity.ok(Map.of("user", res));
    }
}
