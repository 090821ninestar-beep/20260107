package com.megaz.backend.controller;


import com.megaz.backend.service.AuthService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final com.megaz.backend.repository.UserRepository userRepository;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
        authService.signup(request.getUsername(), request.getPassword(), request.getRegion(), request.getName());
        return ResponseEntity.ok("User registered successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request, jakarta.servlet.http.HttpSession session) {
        authService.login(request.getUsername(), request.getPassword(), request.getRegion());
        // Configure session in Redis
        session.setAttribute("region", request.getRegion());
        
        String name = userRepository.findByUsername(request.getUsername())
                .map(com.megaz.backend.domain.User::getName)
                .orElse("User");

        return ResponseEntity.ok(new AuthResponse(session.getId(), request.getRegion(), name));
    }

    @PostMapping("/admin/login")
    public ResponseEntity<?> adminLogin(@RequestBody LoginRequest request, jakarta.servlet.http.HttpSession session) {
        authService.loginAdmin(request.getUsername(), request.getPassword(), request.getRegion());
        session.setAttribute("region", request.getRegion());
        
        String name = userRepository.findByUsername(request.getUsername())
                .map(com.megaz.backend.domain.User::getName)
                .orElse("Admin");

        return ResponseEntity.ok(new AuthResponse(session.getId(), request.getRegion(), name));
    }

    @Data
    static class SignupRequest {
        private String username;
        private String password;
        private String region;
        private String name;
    }

    @Data
    static class LoginRequest {
        private String username;
        private String password;
        private String region;
    }

    @Data
    @AllArgsConstructor
    static class AuthResponse {
        private String sessionId;
        private String region;
        private String name;
    }


}
