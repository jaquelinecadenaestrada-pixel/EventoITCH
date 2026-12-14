package evento.itch.service.jpa;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import evento.itch.model.Agenda;
import evento.itch.repository.AgendaRepository;
import evento.itch.service.IAgendaService;

@Service
@Primary
public class AgendaServiceJpa implements IAgendaService {

    @Autowired
    private AgendaRepository repoAgenda;

    @Override
    public List<Agenda> buscarTodasAgendas() {
        return repoAgenda.findByEstatus(1);
    }

    @Override
    public Agenda buscarAgendaPorId(Long id) {
        return repoAgenda.findById(id).orElse(null);
    }

    @Override
    public void guardarAgenda(Agenda agenda) {
        repoAgenda.save(agenda);
    }

    @Override
    public void eliminarAgenda(Long id) {
        Agenda a = buscarAgendaPorId(id);
        if (a != null) {
            a.setEstatus(0);
            repoAgenda.save(a);
        }
    }

    @Override
    public boolean existeTraslape(Long espacioId, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, Long eventoId) {
        return !repoAgenda.findTraslapes(espacioId, fecha, horaInicio, horaFin, eventoId).isEmpty();
    }

    @Override
    public Agenda buscarTraslape(Long espacioId, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, Long eventoId) {
        List<Agenda> traslapes = repoAgenda.findTraslapes(espacioId, fecha, horaInicio, horaFin, eventoId);
        if (!traslapes.isEmpty()) {
            return traslapes.get(0);
        }
        return null;
    }
}