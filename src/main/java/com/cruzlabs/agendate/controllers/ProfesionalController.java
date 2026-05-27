package com.cruzlabs.agendate.controllers;

import com.cruzlabs.agendate.entities.Profesional;
import com.cruzlabs.agendate.services.ProfesionalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/profesionales")
public class ProfesionalController {

    @Autowired
    private ProfesionalService profesionalService;

    // Crear nuevo profesional
    @PostMapping
    public ResponseEntity<?> crearProfesional(@RequestBody Profesional profesional) {
        try {
            Profesional nuevo = profesionalService.guardarProfesional(profesional);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al crear profesional: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Actualizar profesional existente
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarProfesional(@PathVariable Long id, @RequestBody Profesional profesional) {
        try {
            profesional.setId(id);
            Profesional actualizado = profesionalService.guardarProfesional(profesional);
            return ResponseEntity.ok(actualizado);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al actualizar profesional: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Obtener profesional por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerProfesional(@PathVariable Long id) {
        return profesionalService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Obtener todos los profesionales
    @GetMapping
    public List<Profesional> listarTodos() {
        return profesionalService.listarTodos();
    }

    // Obtener solo profesionales activos
    @GetMapping("/activos")
    public List<Profesional> listarActivos() {
        return profesionalService.listarActivos();
    }

    // Eliminar profesional
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarProfesional(@PathVariable Long id) {
        try {
            profesionalService.eliminarProfesional(id);
            Map<String, String> respuesta = new HashMap<>();
            respuesta.put("mensaje", "Profesional eliminado correctamente");
            return ResponseEntity.ok(respuesta);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Cambiar estado (activo/inactivo)
    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id, @RequestBody Map<String, Boolean> request) {
        try {
            Boolean activo = request.get("activo");
            Profesional actualizado = profesionalService.cambiarEstado(id, activo);
            return ResponseEntity.ok(actualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
