package com.yakovlev.security.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ErrorController implements org.springframework.boot.web.servlet.error.ErrorController {

    @GetMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);

        if (status != null) {
            int statusCode = Integer.parseInt(status.toString());

            if (statusCode == HttpStatus.FORBIDDEN.value()) {
                model.addAttribute("error", "403 - Доступ запрещен");
                model.addAttribute("message", "У вас недостаточно прав для доступа к этой странице");
                return "error";
            } else if (statusCode == HttpStatus.UNAUTHORIZED.value()) {
                model.addAttribute("error", "401 - Неавторизованный доступ");
                model.addAttribute("message", "Требуется аутентификация");
                return "error";
            } else if (statusCode == HttpStatus.NOT_FOUND.value()) {
                model.addAttribute("error", "404 - Страница не найдена");
                model.addAttribute("message", "Запрошенная страница не существует");
                return "error";
            }
        }

        model.addAttribute("error", "Ошибка");
        model.addAttribute("message", "Произошла непредвиденная ошибка");
        return "error";
    }
}