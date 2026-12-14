package evento.itch.service.jpa;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import evento.itch.model.Notificacion;
import evento.itch.model.Usuario;
import evento.itch.repository.NotificacionRepository;
import evento.itch.service.INotificacionService;
import evento.itch.service.IUsuarioService;

@Service
@Primary
public class NotificacionServiceJpa implements INotificacionService {

    @Autowired private NotificacionRepository repoNotificacion;
    @Autowired private IUsuarioService usuarioService;

    @Override
    public List<Notificacion> buscarTodasNotificaciones() {
        return repoNotificacion.findByEstatus(1);
    }

    @Override
    public void enviarNotificacion(Long usuarioId, String titulo, String mensaje, String tipo) {
        Usuario usuario = usuarioService.buscarUsuarioPorId(usuarioId);
        if (usuario != null) {
            Notificacion n = new Notificacion();
            n.setUsuario(usuario);
            n.setTitulo(titulo);
            n.setMensaje(mensaje);
            n.setTipo(tipo);
            n.setFechaEnvio(LocalDateTime.now());
            n.setLeido(false);
            n.setEstatus(1);
            repoNotificacion.save(n);
        }
    }

    @Override
    public void marcarComoLeida(Long id) {
        Notificacion n = repoNotificacion.findById(id).orElse(null);
        if (n != null) { 
            n.setLeido(true); 
            repoNotificacion.save(n); 
        }
    }
}