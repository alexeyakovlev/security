package com.yakovlev.security.controller;

import com.yakovlev.security.dto.UserDTO;
import com.yakovlev.security.exception.UserNotFoundException;
import com.yakovlev.security.service.AuthService;
import com.yakovlev.security.service.OurUserDetailedService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class AdminController {

    private final OurUserDetailedService userService;
    private final AuthService authService;

    @GetMapping("/users")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        userService.getAllUsers();
        return ResponseEntity.ok(List.of());
    }

    @PostMapping("/block/{username}")
    public ResponseEntity<String> blockOrUnlockUserAccount(@PathVariable String username) throws UserNotFoundException {
        userService.blockOrUnblockUser(username);
        return ResponseEntity.ok("Account " + username + " has been unlocked");
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(Map.of(
                "activeUsers", 100,
                "lockedAccounts", 5,
                "totalLogins", 1000
        ));
    }

    @GetMapping("users/{userId}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long userId) throws UserNotFoundException {
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    @DeleteMapping("/users/delete/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId) throws UserNotFoundException {
        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }
}