package com.cruzlabs.agendate.controllers;

import com.cruzlabs.agendate.entities.Servicio;
import com.cruzlabs.agendate.services.ServicioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/servicios")
public class ServicioController {

    @Autowired
    private ServicioService servicioService;

    // Crear nuevo servicio
    @PostMapping
    public ResponseEntity<?> crearServicio(@RequestBody Servicio servicio) {
        try {
            Servicio nuevo = servicioService.guardarServicio(servicio);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al crear servicio: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Actualizar servicio existente
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarServicio(@PathVariable Long id, @RequestBody Servicio servicio) {
        try {
            servicio.setId(id);
            Servicio actualizado = servicioService.guardarServicio(servicio);
            return ResponseEntity.ok(actualizado);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al actualizar servicio: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Obtener servicio por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerServicio(@PathVariable Long id) {
        return servicioService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Obtener todos los servicios
    @GetMapping
    public List<Servicio> listarTodos() {
        return servicioService.listarTodos();
    }

    // Obtener solo servicios activos
    @GetMapping("/activos")
    public List<Servicio> listarActivos() {
        return servicioService.listarActivos();
    }

    // Buscar servicios por nombre
    @GetMapping("/buscar")
    public List<Servicio> buscarPorNombre(@RequestParam String nombre) {
        return servicioService.buscarPorNombre(nombre);
    }

    // Eliminar servicio
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarServicio(@PathVariable Long id) {
        try {
            servicioService.eliminarServicio(id);
            Map<String, String> respuesta = new HashMap<>();
            respuesta.put("mensaje", "Servicio eliminado correctamente");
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
            Servicio actualizado = servicioService.cambiarEstado(id, activo);
            return ResponseEntity.ok(actualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
