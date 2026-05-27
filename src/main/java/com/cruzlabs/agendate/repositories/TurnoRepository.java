package com.cruzlabs.agendate.repositories;

import com.cruzlabs.agendate.entities.Turno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TurnoRepository extends JpaRepository<Turno, Long> {
    
    // Buscar por profesional y rango de fechas
    List<Turno> findByProfesionalIdAndFechaHoraBetween(Long profesionalId, 
                                                        LocalDateTime inicio, 
                                                        LocalDateTime fin);
    
    // Buscar por token de cancelación
    Optional<Turno> findByCancelToken(String cancelToken);
    
    // Buscar turnos futuros por cliente
    List<Turno> findByClienteIdAndFechaHoraAfter(Long clienteId, LocalDateTime fecha);
    

    List<Turno> findByClienteId(Long clienteId);

    // Buscar por estado
    List<Turno> findByEstado(String estado);
}