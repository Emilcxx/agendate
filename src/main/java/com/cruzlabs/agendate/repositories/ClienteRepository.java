package com.cruzlabs.agendate.repositories;

import com.cruzlabs.agendate.entities.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    
    // Buscar cliente por teléfono (útil para ver si ya existe)
    Optional<Cliente> findByTelefono(String telefono);
    
    // Buscar cliente por email
    Optional<Cliente> findByEmail(String email);
}