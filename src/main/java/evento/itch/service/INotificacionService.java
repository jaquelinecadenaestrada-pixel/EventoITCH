package evento.itch.service;

import java.util.List;
import evento.itch.model.Notificacion;

public interface INotificacionService {
    List<Notificacion> buscarTodasNotificaciones();
    void enviarNotificacion(Long usuarioId, String titulo, String mensaje, String tipo);
    void marcarComoLeida(Long id);
}