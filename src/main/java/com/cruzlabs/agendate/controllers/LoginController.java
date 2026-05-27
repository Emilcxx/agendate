package com.cruzlabs.agendate.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import java.util.HashMap;
import java.util.Map;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/api/auth/rol")
    @ResponseBody
    public Map<String, String> getRol() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(granted -> granted.getAuthority().equals("ROLE_ADMIN"));
        Map<String, String> response = new HashMap<>();
        response.put("rol", isAdmin ? "ADMIN" : "PROFESIONAL");
        return response;
    }

   @GetMapping("/api/auth/username")
@ResponseBody
public Map<String, String> getUsername() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    Map<String, String> response = new HashMap<>();
    response.put("username", auth.getName());
    return response;
}
}