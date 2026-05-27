package com.cruzlabs.agendate.controllers;

import com.cruzlabs.agendate.services.TurnoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/cancelar")
public class CancelacionController {

    @Autowired
    private TurnoService turnoService;

    @GetMapping("/{token}")
    public String cancelarTurno(@PathVariable String token, Model model) {
        try {
            boolean cancelado = turnoService.cancelarPorToken(token);
            if (cancelado) {
                model.addAttribute("mensaje", "✅ ¡Turno cancelado con éxito!");
                model.addAttribute("exito", true);
            } else {
                model.addAttribute("mensaje", "❌ Token inválido o turno ya cancelado.");
                model.addAttribute("exito", false);
            }
        } catch (RuntimeException e) {
            model.addAttribute("mensaje", "⏰ El link de cancelación ha expirado.");
            model.addAttribute("exito", false);
        }
        return "cancelacion";
    }
}