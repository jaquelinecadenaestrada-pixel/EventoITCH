package evento.itch.service;

import java.util.List;
import evento.itch.model.Clima;
import evento.itch.model.Evento;

public interface IClimaService {
    Clima consultarClimaYEvaluarRiesgo(Evento evento, double lat, double lon, String ciudad);
    Clima buscarUltimoClimaPorEvento(Long eventoId);
    List<Clima> buscarTodosLosClimas();
}