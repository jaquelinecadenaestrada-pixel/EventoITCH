package evento.itch.service;

import java.util.List;
import evento.itch.model.Evento;

public interface IEventoService {
    List<Evento> buscarTodosEventos();
    Evento buscarEventoPorId(Long id);
    void guardarEvento(Evento evento);
    void eliminarEvento(Long id);
}