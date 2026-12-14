package evento.itch.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import evento.itch.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    List<Usuario> findByEstatus(Integer estatus, Sort sort);
    
    Optional<Usuario> findByEmailIgnoreCase(String email);
    
    // 👇 Usamos findFirst para evitar el error NonUniqueResultException si hay duplicados
    Optional<Usuario> findFirstByUsername(String username);
}