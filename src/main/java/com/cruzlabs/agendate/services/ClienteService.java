package com.cruzlabs.agendate.services;

import com.cruzlabs.agendate.entities.Cliente;
import com.cruzlabs.agendate.entities.Turno;
import com.cruzlabs.agendate.repositories.ClienteRepository;
import com.cruzlabs.agendate.repositories.TurnoRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

     @Autowired
    private TurnoRepository turnoRepository;  // 

    // Guardar cliente
    public Cliente guardarCliente(Cliente cliente) {
        // Capitalizar nombre
        String nombreCapitalizado = capitalizarNombre(cliente.getNombre());
        cliente.setNombre(nombreCapitalizado);
        
        // Limpiar teléfono (solo números)
        String telefonoLimpio = cliente.getTelefono().replaceAll("[^0-9]", "");
        cliente.setTelefono(telefonoLimpio);
        
        // Email a minúsculas
        if (cliente.getEmail() != null && !cliente.getEmail().isEmpty()) {
            cliente.setEmail(cliente.getEmail().toLowerCase());
        }
        
        // Si es nuevo, asignar fecha de registro
        if (cliente.getId() == null) {
            cliente.setFechaRegistro(LocalDateTime.now());
        }
        
        try {
            return clienteRepository.save(cliente);
        } catch (DataIntegrityViolationException e) {
            if (e.getMessage().contains("clientes.UKdtxgio8utms5uc0q7ywit7bp7")) {
                throw new RuntimeException("Ya existe un cliente con ese número de teléfono");
            }
            throw new RuntimeException("Error al guardar el cliente: " + e.getMessage());
        }
    }

    // Buscar por ID
    public Optional<Cliente> buscarPorId(Long id) {
        return clienteRepository.findById(id);
    }

    // Buscar por teléfono
    public Optional<Cliente> buscarPorTelefono(String telefono) {
        String telefonoLimpio = telefono.replaceAll("[^0-9]", "");
        return clienteRepository.findByTelefono(telefonoLimpio);
    }

    // Listar todos los clientes
    public List<Cliente> listarTodos() {
        return clienteRepository.findAll();
    }

 public void eliminarCliente(Long id) {
    Cliente cliente = clienteRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
    
    List<Turno> turnos = turnoRepository.findByClienteId(id);
    if (!turnos.isEmpty()) {
        throw new RuntimeException("No se puede eliminar el cliente porque tiene " + turnos.size() + " turno(s) asociado(s)");
    }
    
    clienteRepository.delete(cliente);  // ← CAMBIADO: uso el objeto cliente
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