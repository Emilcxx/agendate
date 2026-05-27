package com.cruzlabs.agendate.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/agenda")
    public String agenda(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(granted -> granted.getAuthority().equals("ROLE_ADMIN"));
        model.addAttribute("isAdmin", isAdmin);
        
        if (isAdmin) {
            model.addAttribute("rol", "ADMIN");
        } else {
            model.addAttribute("rol", "PROFESIONAL");
        }
        
        return "agenda";
    }

    @GetMapping("/admin/servicios")
    public String adminServicios() {
        return "admin-servicios";
    }

    @GetMapping("/admin/clientes")
    public String adminClientes() {
        return "admin-clientes";
    }

    @GetMapping("/admin/profesionales")
    public String adminProfesionales() {
        return "admin-profesionales";
    }
}