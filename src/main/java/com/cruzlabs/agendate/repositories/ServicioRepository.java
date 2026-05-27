package com.cruzlabs.agendate.repositories;

import com.cruzlabs.agendate.entities.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ServicioRepository extends JpaRepository<Servicio, Long> {
    
    // Buscar servicios activos
    List<Servicio> findByActivoTrue();
    
    // Buscar por nombre
    List<Servicio> findByNombreContainingIgnoreCase(String nombre);
}