package evento.itch.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import evento.itch.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findByEstatus(Integer estatus);
    
    // Busca todas las categorías con ese nombre (sin importar mayúsculas o estatus)
    List<Categoria> findByNombreIgnoreCase(String nombre);
}