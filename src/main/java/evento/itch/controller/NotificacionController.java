package evento.itch.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import evento.itch.model.Notificacion;
import evento.itch.model.Usuario;
import evento.itch.service.INotificacionService;
import evento.itch.service.IUsuarioService;

@Controller
@RequestMapping("/notificacion")
public class NotificacionController {

    @Autowired private INotificacionService notificacionService;
    @Autowired private IUsuarioService usuarioService;

    @GetMapping("/listanotificacion")
    public String mostrarListaNotificacion(Model model, Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        List<Notificacion> lista;

        boolean esAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"));
        boolean esOrganizador = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ORGANIZADOR"));

        if (esAdmin || esOrganizador) {
            lista = notificacionService.buscarTodasNotificaciones();
            model.addAttribute("esAdmin", true);
        } else {
            Usuario user = usuarioService.buscarPorUsername(auth.getName());
            if (user != null) {
                lista = notificacionService.buscarTodasNotificaciones().stream()
                        .filter(n -> n.getUsuario() != null && n.getUsuario().getId().equals(user.getId()))
                        .collect(Collectors.toList());
            } else {
                lista = List.of();
            }
            model.addAttribute("esAdmin", false);
        }

        model.addAttribute("listaNotificacion", lista);
        return "notificacion/listaNotificacion";
    }

    @GetMapping("/marcarleida/{id}")
    public String marcarLeida(@PathVariable("id") Long id, RedirectAttributes attributes) {
        notificacionService.marcarComoLeida(id);
        attributes.addFlashAttribute("msg", "Notificación marcada como leída.");
        return "redirect:/notificacion/listanotificacion";
    }
}