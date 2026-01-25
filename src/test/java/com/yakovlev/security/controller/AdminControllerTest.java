package com.yakovlev.security.controller;

import com.yakovlev.security.dto.UserDTO;
import com.yakovlev.security.exception.UserNotFoundException;
import com.yakovlev.security.model.User;
import com.yakovlev.security.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminController.class)
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllUsers_ShouldReturnUsersList_WhenAdmin() throws Exception {
        UserDTO user1 = new UserDTO();
        user1.setUsername("admin");
        UserDTO user2 = new UserDTO();
        user2.setUsername("user");

        when(userService.getAllUsers()).thenReturn(List.of(user1, user2));

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].username").value("admin"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllUsers_ShouldReturnForbidden_WhenNotAdmin() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteUser_ShouldReturnOk_WhenUserExists() throws Exception, UserNotFoundException {
        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/admin/users/{id}", 1L).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string("User deleted successfully"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteUser_ShouldReturnNotFound_WhenUserDoesNotExist() throws Exception, UserNotFoundException {
        doThrow(new UserNotFoundException("User not found")).when(userService).deleteUser(99L);

        mockMvc.perform(delete("/api/admin/users/{id}", 99L).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getUserById_ShouldReturnUser_WhenExists() throws Exception, UserNotFoundException {
        UserDTO userDTO = new UserDTO();
        userDTO.setUsername("testuser");
        userDTO.setEmail("test@example.com");

        when(userService.getUserById(1L)).thenReturn(userDTO);

        mockMvc.perform(get("/api/admin/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testuser"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getUserByUsername_ShouldReturnUser_WhenExists() throws Exception, UserNotFoundException {
        User user = new User();
        user.setUsername("testuser");
        user.setEmail("test@example.com");

        when(userService.getUserByUsername("testuser")).thenReturn(user);

        mockMvc.perform(get("/api/admin/username/{username}", "testuser"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testuser"));
    }
}