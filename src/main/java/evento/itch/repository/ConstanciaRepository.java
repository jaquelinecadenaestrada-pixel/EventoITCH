package evento.itch.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import evento.itch.model.Constancia;

public interface ConstanciaRepository extends JpaRepository<Constancia, Long> {
    List<Constancia> findByEstatus(Integer estatus);
    List<Constancia> findByEstudianteIdAndEstatus(Long estudianteId, Integer estatus);
    Optional<Constancia> findByFolioUnico(String folioUnico);
}