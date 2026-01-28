package com.yakovlev.security.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Map;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MainController.class)
class MainControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void homeShouldReturnIndexPage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeDoesNotExist("name", "login"));
    }

    @Test
    @WithMockUser
    void userEndpointShouldReturnUserPageWithAttributes() throws Exception {
        Map<String, Object> attributes = Map.of(
                "name", "Test User",
                "login", "testuser",
                "id", 12345,
                "email", "test@example.com",
                "avatar_url", "http://example.com/avatar.jpg"
        );

        OAuth2User oauth2User = new DefaultOAuth2User(
                Collections.emptyList(),
                attributes,
                "login"
        );

        mockMvc.perform(get("/user")
                        .with(SecurityMockMvcRequestPostProcessors.oauth2Login()
                                .oauth2User(oauth2User)))
                .andExpect(status().isOk())
                .andExpect(view().name("user"))
                .andExpect(model().attribute("name", "Test User"))
                .andExpect(model().attribute("login", "testuser"))
                .andExpect(model().attribute("id", 12345))
                .andExpect(model().attribute("email", "test@example.com"))
                .andExpect(model().attribute("avatarUrl", "http://example.com/avatar.jpg"));
    }

    @Test
    @WithMockUser
    void userEndpointShouldHandleNullAttributes() throws Exception {
        Map<String, Object> attributes = Map.of("login", "testuser");
        OAuth2User oauth2User = new DefaultOAuth2User(
                Collections.emptyList(),
                attributes,
                "login"
        );

        mockMvc.perform(get("/user")
                        .with(oauth2Login().oauth2User(oauth2User)))
                .andExpect(status().isOk())
                .andExpect(model().attribute("name", "Не указано"))
                .andExpect(model().attribute("email", "Не указан"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminEndpointShouldReturnAdminPage() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin"));
    }

    @Test
    @WithMockUser
    void securedEndpointShouldReturnSecuredPage() throws Exception {
        mockMvc.perform(get("/secured"))
                .andExpect(status().isOk())
                .andExpect(view().name("secured"));
    }
}