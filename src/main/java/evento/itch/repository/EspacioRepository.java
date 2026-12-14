package evento.itch.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import evento.itch.model.Espacio;

public interface EspacioRepository extends JpaRepository<Espacio, Long> {
    List<Espacio> findByEstatus(Integer estatus);
    Optional<Espacio> findByNombreIgnoreCase(String nombre);
}