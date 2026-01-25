package com.yakovlev.security.controller;

import com.yakovlev.security.dto.LoginRequest;
import com.yakovlev.security.dto.RegisterRequest;
import com.yakovlev.security.exception.UserAlreadyExistsException;
import com.yakovlev.security.model.User;
import com.yakovlev.security.service.AuthService;
import com.yakovlev.security.util.UserMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {


    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) throws UserAlreadyExistsException {
        User user = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UserMapper.toUserDTO(user));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authService.login(request);
        return ResponseEntity.ok()
                .header("X-Auth-Status", "success")
                .body("Login successful for user: " + authentication.getName());
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        User user = authService.getCurrentUser();
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User not authenticated");
        }
        return ResponseEntity.ok(UserMapper.toUserDTO(user));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok("Logged out successfully");
    }
}