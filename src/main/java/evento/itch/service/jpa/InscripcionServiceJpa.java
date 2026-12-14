package evento.itch.service.jpa;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import evento.itch.model.CodigoQR;
import evento.itch.model.Evento;
import evento.itch.model.Inscripcion;
import evento.itch.model.Usuario;
import evento.itch.repository.AsistenciaRepository; // 👈 Importante
import evento.itch.repository.CodigoQRRepository; // 👈 Importante
import evento.itch.repository.InscripcionRepository;
import evento.itch.service.IEventoService;
import evento.itch.service.IInscripcionService;
import evento.itch.service.IUsuarioService;

@Service
@Primary
public class InscripcionServiceJpa implements IInscripcionService {

    @Autowired private InscripcionRepository repoInscripcion;
    @Autowired private IEventoService eventoService;
    @Autowired private IUsuarioService usuarioService;
    
    // 👇 NUEVOS REPOSITORIOS PARA LIMPIEZA PROFUNDA 👇
    @Autowired private CodigoQRRepository repoQR;
    @Autowired private AsistenciaRepository repoAsistencia;

    @Override
    public List<Inscripcion> buscarTodasInscripciones() {
        return repoInscripcion.findAll();
    }

    @Override
    public Inscripcion buscarInscripcionPorId(Long id) {
        return repoInscripcion.findById(id).orElse(null);
    }

    @Override
    public void guardarInscripcion(Inscripcion inscripcion) {
        repoInscripcion.save(inscripcion);
    }

    @Override
    @Transactional
    public String inscribirEstudiante(Long eventoId, Long estudianteId) {
        Evento evento = eventoService.buscarEventoPorId(eventoId);
        Usuario usuario = usuarioService.buscarUsuarioPorId(estudianteId);
        
        if (evento == null || evento.getEstatus() == 0) return "El evento no existe o está inactivo.";
        if (usuario == null) return "El usuario no existe.";

        List<Inscripcion> existentes = repoInscripcion.findByEstudianteId(estudianteId);
        for (Inscripcion i : existentes) {
            if (i.getEvento().getId().equals(eventoId)) {
                if ("INSCRITO".equals(i.getEstado()) || "PENDIENTE".equals(i.getEstado())) {
                    return "Ya estás inscrito o tienes una solicitud pendiente en este evento.";
                }
            }
        }

        String nuevoEstado = "INSCRITO";
        
        if ("INVITADO".equals(usuario.getTipoUsuario()) || "ROLE_INVITADO".equals(usuario.getRol())) {
            nuevoEstado = "PENDIENTE";
        } else {
            long inscritos = contarInscritos(eventoId);
            if (evento.getCupoMaximo() != null && inscritos >= evento.getCupoMaximo()) {
                nuevoEstado = "EN_LISTA_ESPERA";
            }
        }

        Inscripcion nuevaInscripcion = new Inscripcion();
        nuevaInscripcion.setEvento(evento);
        nuevaInscripcion.setEstudiante(usuario);
        nuevaInscripcion.setFechaInscripcion(LocalDateTime.now());
        nuevaInscripcion.setEstado(nuevoEstado);
        nuevaInscripcion.setEstatus(1);
        repoInscripcion.save(nuevaInscripcion);

        return "OK";
    }

    @Override
    @Transactional
    public void aprobarInscripcion(Long inscripcionId) {
        Inscripcion i = buscarInscripcionPorId(inscripcionId);
        if (i != null && "PENDIENTE".equals(i.getEstado())) {
            long inscritos = contarInscritos(i.getEvento().getId());
            if (i.getEvento().getCupoMaximo() != null && inscritos >= i.getEvento().getCupoMaximo()) {
                i.setEstado("EN_LISTA_ESPERA");
            } else {
                i.setEstado("INSCRITO");
            }
            repoInscripcion.save(i);
        }
    }

    @Override
    @Transactional
    public void rechazarInscripcion(Long inscripcionId) {
        Inscripcion i = buscarInscripcionPorId(inscripcionId);
        if (i != null && "PENDIENTE".equals(i.getEstado())) {
            i.setEstado("RECHAZADO");
            i.setEstatus(0); 
            repoInscripcion.save(i);
        }
    }

    @Override
    @Transactional
    public void eliminarInscripcion(Long id) {
        Inscripcion ins = buscarInscripcionPorId(id);
        if (ins != null) {
            boolean eraInscrito = "INSCRITO".equals(ins.getEstado());
            Long eventoId = ins.getEvento().getId();

            // 👇 BORRADO FÍSICO EN CASCADA (Para no dejar rastro) 👇
            
            // 1. Borramos el QR si existe
            Optional<CodigoQR> qr = repoQR.findByInscripcionIdAndEstatus(id, 1);
            if (qr.isPresent()) {
                repoQR.delete(qr.get());
            }

            // 2. Borramos la asistencia si existe
            List<evento.itch.model.Asistencia> asistencias = repoAsistencia.findByEstatus(1);
            for (evento.itch.model.Asistencia a : asistencias) {
                if (a.getInscripcion() != null && a.getInscripcion().getId().equals(id)) {
                    repoAsistencia.delete(a);
                }
            }

            // 3. Finalmente borramos la inscripción
            repoInscripcion.delete(ins);
            // 👆 FIN BORRADO FÍSICO 👆

            // Si era un inscrito oficial, subimos al siguiente de la lista de espera
            if (eraInscrito) {
                List<Inscripcion> enEspera = repoInscripcion.findByEventoIdAndEstadoAndEstatus(eventoId, "EN_LISTA_ESPERA", 1);
                if (!enEspera.isEmpty()) {
                    Inscripcion siguiente = enEspera.get(0);
                    siguiente.setEstado("INSCRITO");
                    repoInscripcion.save(siguiente);
                }
            }
        }
    }

    @Override
    public long contarInscritos(Long eventoId) {
        return repoInscripcion.countByEventoIdAndEstadoAndEstatus(eventoId, "INSCRITO", 1);
    }
}