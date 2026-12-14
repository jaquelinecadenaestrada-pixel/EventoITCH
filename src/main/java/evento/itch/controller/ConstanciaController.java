package evento.itch.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import evento.itch.model.Constancia;
import evento.itch.model.Usuario;
import evento.itch.service.IConstanciaService;
import evento.itch.service.IEventoService;
import evento.itch.service.IUsuarioService;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/constancia")
public class ConstanciaController {

    @Autowired private IConstanciaService constanciaService;
    @Autowired private IEventoService eventoService;
    @Autowired private IUsuarioService usuarioService;

    @GetMapping("/listaconstancia")
    public String mostrarListaConstancia(Model model, Authentication auth) {
        List<Constancia> lista = constanciaService.buscarTodasConstancias();
        
        boolean esAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"));
        boolean esStaff = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ORGANIZADOR"));
        
        // Si NO es admin ni organizador, solo ve sus propias constancias
        if (!esAdmin && !esStaff) {
            Usuario user = usuarioService.buscarPorUsername(auth.getName());
            if (user != null) {
                lista = lista.stream()
                        .filter(c -> c.getEstudiante() != null && c.getEstudiante().getId().equals(user.getId()))
                        .collect(Collectors.toList());
            } else {
                lista = List.of();
            }
        }

        model.addAttribute("listaConstancia", lista);
        model.addAttribute("eventos", eventoService.buscarTodosEventos());
        model.addAttribute("estudiantes", usuarioService.buscarTodosUsuarios());
        return "constancia/listaConstancia";
    }

    @PostMapping("/generar")
    public String generarConstancia(@RequestParam("eventoId") Long eventoId,
                                    @RequestParam("estudianteId") Long estudianteId,
                                    Authentication auth,
                                    RedirectAttributes attributes) {
        
        // 👇 VALIDACIÓN: SOLO EL ADMINISTRADOR PUEDE GENERAR MANUALMENTE 👇
        boolean esAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"));
        if (!esAdmin) {
            attributes.addFlashAttribute("error", "Solo el Administrador puede generar constancias manuales (casos especiales).");
            return "redirect:/constancia/listaconstancia";
        }

        Constancia c = constanciaService.generarConstancia(eventoId, estudianteId);
        if (c != null) {
            attributes.addFlashAttribute("msg", "Constancia generada con folio: " + c.getFolioUnico());
        } else {
            attributes.addFlashAttribute("error", "Error al generar la constancia. Verifica que el alumno haya asistido al evento.");
        }
        return "redirect:/constancia/listaconstancia";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarConstancia(@PathVariable("id") Long id, RedirectAttributes attributes) {
        constanciaService.eliminarConstancia(id);
        attributes.addFlashAttribute("msg", "Constancia eliminada correctamente");
        return "redirect:/constancia/listaconstancia";
    }
}