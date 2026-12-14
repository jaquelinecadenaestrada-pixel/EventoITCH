package evento.itch.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import evento.itch.model.Clima;

public interface ClimaRepository extends JpaRepository<Clima, Long> {
    List<Clima> findByEstatus(Integer estatus);
    Optional<Clima> findTopByEventoIdAndEstatusOrderByFechaConsultaDesc(Long eventoId, Integer estatus);
}