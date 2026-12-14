package evento.itch.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import evento.itch.model.Inscripcion;

public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {
    List<Inscripcion> findByEstatus(Integer estatus);
    List<Inscripcion> findByEventoIdAndEstadoAndEstatus(Long eventoId, String estado, Integer estatus);
    long countByEventoIdAndEstadoAndEstatus(Long eventoId, String estado, Integer estatus);
    
    // 👇 CORREGIDO: Se quitó el AndEstatus para que traiga también las CANCELADAS
    List<Inscripcion> findByEstudianteId(Long estudianteId); 
}