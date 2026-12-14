package evento.itch.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import evento.itch.model.Asistencia;
import evento.itch.model.Usuario;
import evento.itch.service.IAsistenciaService;
import evento.itch.service.ICodigoQRService;
import evento.itch.service.IInscripcionService;
import evento.itch.service.IUsuarioService;

@Controller
@RequestMapping("/asistencia")
public class AsistenciaController {

    @Autowired private IAsistenciaService asistenciaService;
    @Autowired private IInscripcionService inscripcionService;
    @Autowired private ICodigoQRService qrService;
    @Autowired private IUsuarioService usuarioService;

    private boolean tieneRol(Authentication auth, String rol) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> rol.equals(a.getAuthority()));
    }

    @GetMapping("/listaasistencia")
    public String mostrarListaAsistencia(Model model, Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return "redirect:/login";

        boolean esStaff = tieneRol(auth, "ROLE_ADMINISTRADOR") || tieneRol(auth, "ROLE_ORGANIZADOR") || tieneRol(auth, "ROLE_RECURSOS_HUMANOS");
        boolean esAdmin = tieneRol(auth, "ROLE_ADMINISTRADOR");

        List<Asistencia> lista;
        if (esStaff) {
            lista = asistenciaService.buscarTodasAsistencias();
        } else {
            Usuario userLogueado = usuarioService.buscarPorUsername(auth.getName());
            if (userLogueado != null && userLogueado.getId() != null) {
                Long miId = userLogueado.getId();
                lista = asistenciaService.buscarTodasAsistencias().stream()
                        .filter(a -> a.getEstudiante() != null && miId.equals(a.getEstudiante().getId()))
                        .collect(Collectors.toList());
            } else {
                lista = List.of();
            }
        }

        model.addAttribute("esStaff", esStaff);
        model.addAttribute("esAdmin", esAdmin);
        model.addAttribute("listaAsistencia", lista);
        return "asistencia/listaAsistencia";
    }

    @GetMapping("/registrar")
    public String mostrarFormularioRegistro(Model model) {
        model.addAttribute("inscripciones", inscripcionService.buscarTodasInscripciones());
        return "asistencia/formAsistencia";
    }

    @PostMapping("/registrar-manual")
    public String registrarManual(@RequestParam("inscripcionId") Long inscripcionId, RedirectAttributes attributes) {
        Asistencia a = asistenciaService.registrarAsistenciaManual(inscripcionId);
        if (a == null) {
            attributes.addFlashAttribute("error", "No se pudo registrar. Revisa si la inscripción es válida, si ya estaba registrada, o si está fuera del horario permitido.");
        } else {
            attributes.addFlashAttribute("msg", "Asistencia manual registrada.");
        }
        return "redirect:/asistencia/listaasistencia";
    }

    @PostMapping("/forzar")
    public String forzarAsistencia(@RequestParam("inscripcionId") Long inscripcionId, 
                                   Authentication auth, 
                                   RedirectAttributes attributes) {
        if (tieneRol(auth, "ROLE_ADMINISTRADOR")) {
            Asistencia a = asistenciaService.forzarAsistenciaAdmin(inscripcionId);
            if (a != null) {
                attributes.addFlashAttribute("msg", "Asistencia forzada por el Administrador (fuera de horario).");
            } else {
                attributes.addFlashAttribute("error", "No se pudo forzar. Verifica que la inscripción sea válida y no tenga asistencia previa.");
            }
        } else {
            attributes.addFlashAttribute("error", "Solo un Administrador puede forzar la asistencia.");
        }
        return "redirect:/asistencia/listaasistencia";
    }

    @GetMapping("/validar-qr")
    public String mostrarValidarQR() {
        return "asistencia/validarQR";
    }

    @PostMapping("/procesar-qr")
    public String procesarQR(@RequestParam("codigoHash") String codigoHash, RedirectAttributes attributes) {
        // El servicio devuelve un String (mensaje de error o "OK")
        String resultado = qrService.validarYUsarQR(codigoHash);
        
        if ("OK".equals(resultado)) {
            attributes.addFlashAttribute("msg", "✅ Código QR válido. Asistencia registrada correctamente.");
        } else {
            // Si no es OK, mostramos el mensaje de error del servicio (Aún no es hora, ya expiró, etc.)
            attributes.addFlashAttribute("error", resultado);
        }
        return "redirect:/asistencia/validar-qr";
    }
}