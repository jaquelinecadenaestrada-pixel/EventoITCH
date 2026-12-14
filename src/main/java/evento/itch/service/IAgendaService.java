package evento.itch.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import evento.itch.model.Agenda;

public interface IAgendaService {
    List<Agenda> buscarTodasAgendas();
    Agenda buscarAgendaPorId(Long id);
    void guardarAgenda(Agenda agenda);
    void eliminarAgenda(Long id);
    
    // 👇 Ahora reciben el eventoId para saber si deben ignorarse a sí mismos
    boolean existeTraslape(Long espacioId, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, Long eventoId);
    Agenda buscarTraslape(Long espacioId, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, Long eventoId);
}