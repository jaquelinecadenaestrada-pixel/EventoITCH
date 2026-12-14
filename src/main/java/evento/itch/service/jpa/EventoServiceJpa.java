package evento.itch.service.jpa;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import evento.itch.model.Evento;
import evento.itch.model.Inscripcion;
import evento.itch.repository.EventoRepository;
import evento.itch.repository.InscripcionRepository;
import evento.itch.service.IEventoService;

@Service
@Primary
public class EventoServiceJpa implements IEventoService {

    @Autowired private EventoRepository repoEvento;
    @Autowired private InscripcionRepository repoInscripcion;

    @Override
    public List<Evento> buscarTodosEventos() {
        return repoEvento.findByEstatus(1);
    }

    @Override
    public Evento buscarEventoPorId(Long id) {
        return repoEvento.findById(id).orElse(null);
    }

    @Override
    public void guardarEvento(Evento evento) {
        // La validación se hace en el Controlador, aquí solo guardamos.
        repoEvento.save(evento);
    }

    @Override
    public void eliminarEvento(Long id) {
        Evento evento = buscarEventoPorId(id);
        if (evento != null) {
            evento.setEstatus(0);
            repoEvento.save(evento);

            List<Inscripcion> inscripciones = repoInscripcion.findByEventoIdAndEstadoAndEstatus(id, "INSCRITO", 1);
            for (Inscripcion i : inscripciones) {
                i.setEstado("CANCELADO");
                i.setEstatus(0);
                repoInscripcion.save(i);
            }
        }
    }
}