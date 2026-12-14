package evento.itch.service;

import java.util.List;

import evento.itch.model.Constancia;

public interface IConstanciaService {
    List<Constancia> buscarTodasConstancias();
    Constancia buscarConstanciaPorId(Long id);
    Constancia generarConstancia(Long eventoId, Long estudianteId);
    void eliminarConstancia(Long id);
}