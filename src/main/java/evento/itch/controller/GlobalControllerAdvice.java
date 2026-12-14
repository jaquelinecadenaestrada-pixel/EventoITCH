package evento.itch.controller;

import evento.itch.model.Usuario;
import evento.itch.service.IUsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    private IUsuarioService usuarioService;

    // Inyecta el usuario a todas las vistas bajo el nombre "usuarioLogueado"
    @ModelAttribute("usuarioLogueado")
    public Usuario getUsuarioLogueado(Authentication auth) {
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            return usuarioService.buscarPorUsername(auth.getName());
        }
        return null;
    }
}
