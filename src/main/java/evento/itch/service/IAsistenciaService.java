package evento.itch.service;

import java.util.List;
import evento.itch.model.Asistencia;

public interface IAsistenciaService {
    List<Asistencia> buscarTodasAsistencias();
    Asistencia registrarAsistenciaQR(Long inscripcionId);
    Asistencia registrarAsistenciaManual(Long inscripcionId);
    Asistencia forzarAsistenciaAdmin(Long inscripcionId); // 👈 NUEVO
    void eliminarAsistencia(Long id);
}