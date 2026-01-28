package com.yakovlev.security.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ErrorController.class)
class ErrorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser
    void errorEndpointShouldHandleForbidden() throws Exception {
        mockMvc.perform(get("/error")
                        .requestAttr("javax.servlet.error.status_code", 403))
                .andExpect(status().isOk())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("error", "403 - Доступ запрещен"))
                .andExpect(model().attribute("message", "У вас недостаточно прав для доступа к этой странице"));
    }

    @Test
    @WithMockUser
    void errorEndpointShouldHandleUnauthorized() throws Exception {
        mockMvc.perform(get("/error")
                        .requestAttr("javax.servlet.error.status_code", 401))
                .andExpect(status().isOk())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("error", "401 - Неавторизованный доступ"))
                .andExpect(model().attribute("message", "Требуется аутентификация"));
    }

    @Test
    @WithMockUser
    void errorEndpointShouldHandleNotFound() throws Exception {
        mockMvc.perform(get("/error")
                        .requestAttr("javax.servlet.error.status_code", 404))
                .andExpect(status().isOk())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("error", "404 - Страница не найдена"))
                .andExpect(model().attribute("message", "Запрошенная страница не существует"));
    }

    @Test
    @WithMockUser
    void errorEndpointShouldHandleUnknownError() throws Exception {
        mockMvc.perform(get("/error")
                        .requestAttr("javax.servlet.error.status_code", 500))
                .andExpect(status().isOk())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("error", "Ошибка"))
                .andExpect(model().attribute("message", "Произошла непредвиденная ошибка"));
    }

    @Test
    @WithMockUser
    void errorEndpointShouldHandleNoStatusCode() throws Exception {
        mockMvc.perform(get("/error"))
                .andExpect(status().isOk())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("error", "Ошибка"))
                .andExpect(model().attribute("message", "Произошла непредвиденная ошибка"));
    }
}