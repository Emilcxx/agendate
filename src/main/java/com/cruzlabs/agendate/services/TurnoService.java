package com.cruzlabs.agendate.services;

import com.cruzlabs.agendate.entities.*;
import com.cruzlabs.agendate.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TurnoService {

    @Autowired
    private TurnoRepository turnoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ProfesionalRepository profesionalRepository;

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private EmailService emailService;

    @Value("${app.base.url}")
    private String baseUrl;

    // Crear un nuevo turno
    public Turno crearTurno(Turno turno, Long clienteId, Long profesionalId, Long servicioId) {
        // Buscar y asignar cliente
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
        turno.setCliente(cliente);

        // Buscar y asignar profesional
        Profesional profesional = profesionalRepository.findById(profesionalId)
                .orElseThrow(() -> new RuntimeException("Profesional no encontrado"));
        turno.setProfesional(profesional);

        // Buscar y asignar servicio
        Servicio servicio = servicioRepository.findById(servicioId)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));
        turno.setServicio(servicio);

        // Validar disponibilidad
        if (!validarDisponibilidad(profesionalId, turno.getFechaHora())) {
            throw new RuntimeException("El horario no está disponible");
        }

        // Generar token de cancelación único
        String token = UUID.randomUUID().toString();
        turno.setCancelToken(token);
        turno.setTokenExpiracion(LocalDateTime.now().plusDays(30));
        turno.setEstado("RESERVADO");

        // Guardar turno
        Turno turnoGuardado = turnoRepository.save(turno);

        // Enviar email de confirmación (si el cliente tiene email)
        if (cliente.getEmail() != null && !cliente.getEmail().isEmpty()) {
            String asunto = "Confirmación de turno - Agendate";
            String cuerpo = "¡Hola " + cliente.getNombre() + "!\n\n" +
                    "Tu turno está confirmado:\n" +
                    "📅 Fecha: " + turno.getFechaHora() + "\n" +
                    "💅 Servicio: " + servicio.getNombre() + "\n" +
                    "👩 Profesional: " + profesional.getNombre() + "\n" +
                    "💰 Precio: $" + servicio.getPrecio() + "\n\n" +
                    "Para cancelar tu turno, hacé clic en este link:\n" +
                    baseUrl + "/cancelar/" + token + "\n\n" +
                    "¡Te esperamos!";

            emailService.enviarEmail(cliente.getEmail(), asunto, cuerpo);
        }

        return turnoGuardado;
    }

    // Validar disponibilidad (sin sobreposiciones)
    private boolean validarDisponibilidad(Long profesionalId, LocalDateTime fechaHora) {
        LocalDateTime inicio = fechaHora.minusMinutes(1); // margen para evitar superposición exacta
        LocalDateTime fin = fechaHora.plusMinutes(1);

        List<Turno> turnosExistentes = turnoRepository.findByProfesionalIdAndFechaHoraBetween(
                profesionalId, inicio, fin);

        return turnosExistentes.isEmpty();
    }

    // Obtener turno por ID
    public Optional<Turno> obtenerTurnoPorId(Long id) {
        return turnoRepository.findById(id);
    }

    // Listar turnos de un profesional por rango de fechas
    public List<Turno> listarTurnosPorProfesional(Long profesionalId, LocalDateTime inicio, LocalDateTime fin) {
        return turnoRepository.findByProfesionalIdAndFechaHoraBetween(profesionalId, inicio, fin);
    }
//METODO agregado guardar turno -controller
public Turno guardarTurno(Turno turno) {
    return turnoRepository.save(turno);
}

    // Cancelar turno por token
    public boolean cancelarPorToken(String token) {
        Optional<Turno> turnoOpt = turnoRepository.findByCancelToken(token);
        if (turnoOpt.isPresent()) {
            Turno turno = turnoOpt.get();
            if (turno.getTokenExpiracion().isBefore(LocalDateTime.now())) {
                throw new RuntimeException("El link de cancelación expiró");
            }
            turno.setEstado("CANCELADO");
            turnoRepository.save(turno);
            return true;
        }
        return false;
    }

    // Cancelar turno (por profesional/admin)
    public void cancelarTurno(Long id) {
        Turno turno = turnoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Turno no encontrado"));
        turno.setEstado("CANCELADO");
        turnoRepository.save(turno);
    }

    // Obtener turnos futuros de un cliente
    public List<Turno> obtenerTurnosFuturosCliente(Long clienteId) {
        return turnoRepository.findByClienteIdAndFechaHoraAfter(clienteId, LocalDateTime.now());
    }
}