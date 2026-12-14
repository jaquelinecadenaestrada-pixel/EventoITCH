package evento.itch.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import evento.itch.model.Notificacion;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
    List<Notificacion> findByUsuarioIdAndEstatus(Long usuarioId, Integer estatus);
    List<Notificacion> findByEstatus(Integer estatus);
}