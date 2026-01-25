package com.yakovlev.security.controller;

import com.yakovlev.security.model.User;
import com.yakovlev.security.service.AuthService;
import com.yakovlev.security.service.UserService;
import com.yakovlev.security.util.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthService authService;

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {
        User user = authService.getCurrentUser();
        return ResponseEntity.ok(UserMapper.toUserDTO(user));
    }
}