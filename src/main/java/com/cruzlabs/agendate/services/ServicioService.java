package com.cruzlabs.agendate.services;

import com.cruzlabs.agendate.entities.Servicio;
import com.cruzlabs.agendate.repositories.ServicioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ServicioService {

    @Autowired
    private ServicioRepository servicioRepository;

    // Guardar servicio (crear o actualizar)
    public Servicio guardarServicio(Servicio servicio) {
        // Normalizar nombre (primera letra mayúscula, resto minúsculas)
        String nombreNormalizado = normalizarNombre(servicio.getNombre());
        servicio.setNombre(nombreNormalizado);
        
        // Si es nuevo, asegurar que está activo por defecto
        if (servicio.getId() == null) {
            servicio.setActivo(true);
        }
        
        return servicioRepository.save(servicio);
    }

    // Obtener servicio por ID
    public Optional<Servicio> obtenerPorId(Long id) {
        return servicioRepository.findById(id);
    }

    // Listar todos los servicios
    public List<Servicio> listarTodos() {
        return servicioRepository.findAll();
    }

    // Listar solo servicios activos
    public List<Servicio> listarActivos() {
        return servicioRepository.findByActivoTrue();
    }

    // Buscar servicios por nombre (coincidencia parcial, sin importar mayúsculas)
    public List<Servicio> buscarPorNombre(String nombre) {
        return servicioRepository.findByNombreContainingIgnoreCase(nombre);
    }

    // Eliminar servicio por ID (borrado físico)
    public void eliminarServicio(Long id) {
        servicioRepository.deleteById(id);
    }

    // Cambiar estado (activo/inactivo) - borrado lógico
    public Servicio cambiarEstado(Long id, Boolean activo) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));
        servicio.setActivo(activo);
        return servicioRepository.save(servicio);
    }

    // Método auxiliar para normalizar nombre
    private String normalizarNombre(String nombre) {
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