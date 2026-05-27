package com.cruzlabs.agendate.repositories;

import com.cruzlabs.agendate.entities.Profesional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProfesionalRepository extends JpaRepository<Profesional, Long> {
    
    // Buscar por teléfono
    Optional<Profesional> findByTelefono(String telefono);
    
    // Buscar por email
    Optional<Profesional> findByEmail(String email);
    
    // Buscar profesionales activos
    List<Profesional> findByActivoTrue();
}