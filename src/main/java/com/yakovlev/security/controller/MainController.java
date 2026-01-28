package com.yakovlev.security.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@Controller
public class MainController {

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/user")
    public String user(@AuthenticationPrincipal OAuth2User principal, Model model) {
        if (principal != null) {
            Map<String, Object> attributes = principal.getAttributes();
            model.addAttribute("name", attributes.get("name"));
            model.addAttribute("login", attributes.get("login"));
            model.addAttribute("id", attributes.get("id"));
            model.addAttribute("email", attributes.get("email"));
            model.addAttribute("avatarUrl", attributes.get("avatar_url"));
        }
        return "user";
    }

    @GetMapping("/admin")
    public String admin() {
        return "admin";
    }

    @GetMapping("/secured")
    public String secured() {
        return "secured";
    }
}