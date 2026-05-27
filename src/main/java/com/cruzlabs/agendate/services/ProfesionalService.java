package com.cruzlabs.agendate.services;

import com.cruzlabs.agendate.entities.Profesional;
import com.cruzlabs.agendate.repositories.ProfesionalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProfesionalService {

    @Autowired
    private ProfesionalRepository profesionalRepository;

    // Guardar profesional (crear o actualizar)
    public Profesional guardarProfesional(Profesional profesional) {
        // Capitalizar nombre
        String nombreCapitalizado = capitalizarNombre(profesional.getNombre());
        profesional.setNombre(nombreCapitalizado);
        
        // Limpiar teléfono (solo números)
        if (profesional.getTelefono() != null) {
            String telefonoLimpio = profesional.getTelefono().replaceAll("[^0-9]", "");
            profesional.setTelefono(telefonoLimpio);
        }
        
        // Email a minúsculas
        if (profesional.getEmail() != null && !profesional.getEmail().isEmpty()) {
            profesional.setEmail(profesional.getEmail().toLowerCase());
        }
        
        // Si es nuevo, asignar fecha de registro
        if (profesional.getId() == null) {
            profesional.setFechaRegistro(LocalDateTime.now());
        }
        
        return profesionalRepository.save(profesional);
    }

    // Obtener profesional por ID
    public Optional<Profesional> obtenerPorId(Long id) {
        return profesionalRepository.findById(id);
    }

    // Obtener profesional por teléfono
    public Optional<Profesional> obtenerPorTelefono(String telefono) {
        String telefonoLimpio = telefono.replaceAll("[^0-9]", "");
        return profesionalRepository.findByTelefono(telefonoLimpio);
    }

    // Listar todos los profesionales
    public List<Profesional> listarTodos() {
        return profesionalRepository.findAll();
    }

    // Listar solo profesionales activos
    public List<Profesional> listarActivos() {
        return profesionalRepository.findByActivoTrue();
    }

    // Eliminar profesional por ID (borrado físico)
    public void eliminarProfesional(Long id) {
        profesionalRepository.deleteById(id);
    }

    // Cambiar estado (activo/inactivo) - borrado lógico
    public Profesional cambiarEstado(Long id, Boolean activo) {
        Profesional profesional = profesionalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Profesional no encontrado"));
        profesional.setActivo(activo);
        return profesionalRepository.save(profesional);
    }

    // Método auxiliar para capitalizar nombre
    private String capitalizarNombre(String nombre) {
        if (nombre == null || nombre.isEmpty()) return nombre;
        String[] palabras = nombre.toLowerCase().split(" ");
        StringBuilder resultado = new StringBuilder();
        for (String palabra : palabras) {
            if (!palabra.isEmpty()) {
                resultado.append(Character.toUpperCase(palabra.charAt(0)))
                         .append(palabra.substring(1))
                         .append(" ");
            }
        }
        return resultado.toString().trim();
    }
}