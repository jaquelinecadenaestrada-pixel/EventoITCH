package evento.itch.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import evento.itch.model.Evento;

public interface EventoRepository extends JpaRepository<Evento, Long> {
    List<Evento> findByEstatus(Integer estatus);
    List<Evento> findByTituloContainingIgnoreCaseAndEstatus(String titulo, Integer estatus);
    
    // NUEVO: Para validar que no se repita el nombre
    Optional<Evento> findByTituloIgnoreCaseAndEstatus(String titulo, Integer estatus);
    
    List<Evento> findByCategoriaIdAndEstatus(Long categoriaId, Integer estatus);
    List<Evento> findByEspacioIdAndEstatus(Long espacioId, Integer estatus);
}