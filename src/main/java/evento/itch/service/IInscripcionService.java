package evento.itch.service;

import java.util.List;
import evento.itch.model.Inscripcion;

public interface IInscripcionService {
    List<Inscripcion> buscarTodasInscripciones();
    Inscripcion buscarInscripcionPorId(Long id);
    String inscribirEstudiante(Long eventoId, Long estudianteId);
    void guardarInscripcion(Inscripcion inscripcion);
    void eliminarInscripcion(Long id);
    long contarInscritos(Long eventoId);
    
    // 👇 NUEVOS MÉTODOS 👇
    void aprobarInscripcion(Long inscripcionId);
    void rechazarInscripcion(Long inscripcionId);
}