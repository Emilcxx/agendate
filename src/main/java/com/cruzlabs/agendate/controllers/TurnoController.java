package com.cruzlabs.agendate.controllers;

import com.cruzlabs.agendate.entities.Turno;
import com.cruzlabs.agendate.services.TurnoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/turnos")
public class TurnoController {

    @Autowired
    private TurnoService turnoService;

    // Crear un nuevo turno
    @PostMapping
    public ResponseEntity<?> crearTurno(@RequestBody TurnoRequest request) {
        try {
            Turno nuevoTurno = turnoService.crearTurno(
                request.getTurno(),
                request.getClienteId(),
                request.getProfesionalId(),
                request.getServicioId()
            );
            
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevoTurno);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al crear el turno: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    // Obtener turno por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerTurnoPorId(@PathVariable Long id) {
        Optional<Turno> turno = turnoService.obtenerTurnoPorId(id);
        if (turno.isPresent()) {
            return ResponseEntity.ok(turno.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Listar turnos de un profesional entre dos fechas
    @GetMapping("/profesional/{profesionalId}")
    public ResponseEntity<?> listarTurnosPorProfesional(
            @PathVariable Long profesionalId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        
        List<Turno> turnos = turnoService.listarTurnosPorProfesional(profesionalId, inicio, fin);
        return ResponseEntity.ok(turnos);
    }

    // Cancelar turno (por profesional/admin)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelarTurno(@PathVariable Long id) {
        try {
            turnoService.cancelarTurno(id);
            Map<String, String> respuesta = new HashMap<>();
            respuesta.put("mensaje", "Turno cancelado correctamente");
            return ResponseEntity.ok(respuesta);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
// Marcar turno como COMPLETADO (asistió)
@PatchMapping("/{id}/completar")
public ResponseEntity<?> marcarAsistido(@PathVariable Long id) {
    try {
        Turno turno = turnoService.obtenerTurnoPorId(id)
                .orElseThrow(() -> new RuntimeException("Turno no encontrado"));
        turno.setEstado("COMPLETADO");
        turnoService.guardarTurno(turno);
        Map<String, String> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Turno marcado como asistido");
        return ResponseEntity.ok(respuesta);
    } catch (Exception e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}
    // Obtener turnos futuros de un cliente
    @GetMapping("/cliente/{clienteId}/futuros")
    public ResponseEntity<?> obtenerTurnosFuturosCliente(@PathVariable Long clienteId) {
        List<Turno> turnos = turnoService.obtenerTurnosFuturosCliente(clienteId);
        return ResponseEntity.ok(turnos);
    }

    // Obtener turnos de un profesional en una fecha específica
@GetMapping("/profesional/{profesionalId}/fecha")
public ResponseEntity<?> getTurnosPorFecha(
        @PathVariable Long profesionalId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
    
    LocalDateTime inicio = fecha.atStartOfDay();
    LocalDateTime fin = fecha.plusDays(1).atStartOfDay();
    
    List<Turno> turnos = turnoService.listarTurnosPorProfesional(profesionalId, inicio, fin);
    return ResponseEntity.ok(turnos);
}
}

// Clase auxiliar para recibir los datos del turno
class TurnoRequest {
    private Turno turno;
    private Long clienteId;
    private Long profesionalId;
    private Long servicioId;

    // Getters y Setters
    public Turno getTurno() { return turno; }
    public void setTurno(Turno turno) { this.turno = turno; }

    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }

    public Long getProfesionalId() { return profesionalId; }
    public void setProfesionalId(Long profesionalId) { this.profesionalId = profesionalId; }

    public Long getServicioId() { return servicioId; }
    public void setServicioId(Long servicioId) { this.servicioId = servicioId; }
}