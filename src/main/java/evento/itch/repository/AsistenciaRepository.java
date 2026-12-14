package evento.itch.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import evento.itch.model.Asistencia;

public interface AsistenciaRepository extends JpaRepository<Asistencia, Long> {
    List<Asistencia> findByEstatus(Integer estatus);
    List<Asistencia> findByEventoIdAndEstatus(Long eventoId, Integer estatus);
    boolean existsByInscripcionIdAndEstatus(Long inscripcionId, Integer estatus);
}