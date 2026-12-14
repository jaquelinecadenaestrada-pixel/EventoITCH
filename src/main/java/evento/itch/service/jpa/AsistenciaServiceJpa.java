package evento.itch.service.jpa;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import evento.itch.model.Agenda;
import evento.itch.model.Asistencia;
import evento.itch.model.Evento;
import evento.itch.model.Inscripcion;
import evento.itch.repository.AsistenciaRepository;
import evento.itch.service.IAgendaService;
import evento.itch.service.IAsistenciaService;
import evento.itch.service.IConstanciaService;
import evento.itch.service.IInscripcionService;

@Service
@Primary
public class AsistenciaServiceJpa implements IAsistenciaService {

    @Autowired private AsistenciaRepository repoAsistencia;
    @Autowired private IInscripcionService inscripcionService;
    @Autowired private IAgendaService agendaService;
    @Autowired private IConstanciaService constanciaService; // 👈 NUEVO

    @Override
    public List<Asistencia> buscarTodasAsistencias() {
        return repoAsistencia.findByEstatus(1);
    }

    @Override
    @Transactional
    public Asistencia registrarAsistenciaQR(Long inscripcionId) {
        return registrarAsistencia(inscripcionId, "QR", false);
    }

    @Override
    @Transactional
    public Asistencia registrarAsistenciaManual(Long inscripcionId) {
        return registrarAsistencia(inscripcionId, "MANUAL", false);
    }

    @Override
    @Transactional
    public Asistencia forzarAsistenciaAdmin(Long inscripcionId) {
        return registrarAsistencia(inscripcionId, "MANUAL (ADMIN)", true);
    }

    private Asistencia registrarAsistencia(Long inscripcionId, String metodo, boolean esAdminForzado) {
        if (inscripcionId == null) return null;

        Inscripcion inscripcion = inscripcionService.buscarInscripcionPorId(inscripcionId);
        Integer estatusInsc = inscripcion != null ? inscripcion.getEstatus() : null;

        if (inscripcion == null || !"INSCRITO".equals(inscripcion.getEstado()) || (estatusInsc != null && estatusInsc == 0)) {
            System.out.println("Error Asistencia: La inscripción no está activa o no tiene estado INSCRITO.");
            return null;
        }

        if (repoAsistencia.existsByInscripcionIdAndEstatus(inscripcionId, 1)) {
            System.out.println("Error Asistencia: La asistencia ya fue registrada.");
            return null;
        }

        Evento evento = inscripcion.getEvento();
        if (evento != null && ("CANCELADO".equals(evento.getEstado()) || "FINALIZADO".equals(evento.getEstado()))) {
            System.out.println("Error Asistencia: El evento está cancelado o finalizado.");
            return null;
        }

        // 👇 VALIDACIÓN DE TIEMPO (Si no es Admin forzado) 👇
        if (!esAdminForzado && evento != null) {
            LocalDateTime ahora = LocalDateTime.now();
            LocalDate hoy = LocalDate.now();
            
            Agenda agendaHoy = null;
            for (Agenda a : agendaService.buscarTodasAgendas()) {
                if (a.getEvento() != null && a.getEvento().getId().equals(evento.getId()) 
                        && a.getFecha().equals(hoy) && a.getEstatus() == 1) {
                    agendaHoy = a;
                    break;
                }
            }

            if (agendaHoy != null) {
                LocalDateTime horaInicio = LocalDateTime.of(agendaHoy.getFecha(), agendaHoy.getHoraInicio());
                LocalDateTime horaFin = LocalDateTime.of(agendaHoy.getFecha(), agendaHoy.getHoraFin());
                LocalDateTime tiempoLimiteAntes = horaInicio.minusMinutes(30);

                if (ahora.isBefore(tiempoLimiteAntes)) {
                    System.out.println("Error: Solo se puede registrar asistencia 30 minutos antes del evento.");
                    return null;
                }
                if (ahora.isAfter(horaFin)) {
                    System.out.println("Error: El evento ya finalizó, no se puede registrar asistencia.");
                    return null;
                }
            } else {
                System.out.println("Error: No hay un evento programado para el día de hoy.");
                return null;
            }
        }

        Asistencia asistencia = new Asistencia();
        asistencia.setInscripcion(inscripcion);
        asistencia.setEvento(evento);
        asistencia.setEstudiante(inscripcion.getEstudiante());
        asistencia.setFechaHoraEntrada(LocalDateTime.now());
        asistencia.setMetodoValidacion(metodo);
        asistencia.setAsistio(true);
        asistencia.setEstatus(1);

        Asistencia guardada = repoAsistencia.save(asistencia);

        // 👇 AUTOGENERAR CONSTANCIA AL REGISTRAR ASISTENCIA 👇
        if (evento != null && inscripcion.getEstudiante() != null) {
            try {
                constanciaService.generarConstancia(evento.getId(), inscripcion.getEstudiante().getId());
            } catch (Exception e) {
                System.out.println("Error al generar constancia automática: " + e.getMessage());
            }
        }
        // 👆 FIN AUTOGENERACIÓN 👆

        return guardada;
    }

    @Override
    @Transactional
    public void eliminarAsistencia(Long id) {
        Asistencia a = repoAsistencia.findById(id).orElse(null);
        if (a != null) {
            a.setEstatus(0);
            repoAsistencia.save(a);
        }
    }
}