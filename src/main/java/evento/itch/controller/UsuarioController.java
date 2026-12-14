package evento.itch.controller;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import evento.itch.model.Usuario;
import evento.itch.service.IUsuarioService;
import evento.itch.util.Utilerias;

@Controller
@RequestMapping("/usuario")
public class UsuarioController {

    @Autowired private IUsuarioService usuarioService;

    @Value("${upload.path}")
    private String ruta;

    @GetMapping("/listausuario")
    public String mostrarListaUsuario(@RequestParam(value = "buscar", required = false) String buscar, Model model) {
        List<Usuario> lista = usuarioService.buscarTodosLosUsuarios();
        if (buscar != null && !buscar.trim().isEmpty()) {
            String b = buscar.toLowerCase();
            lista = lista.stream()
                    .filter(u -> (u.getNombre() != null && u.getNombre().toLowerCase().contains(b)) ||
                                 (u.getApellidos() != null && u.getApellidos().toLowerCase().contains(b)) ||
                                 (u.getUsername() != null && u.getUsername().toLowerCase().contains(b)) ||
                                 (u.getNumeroControlOrfc() != null && u.getNumeroControlOrfc().toLowerCase().contains(b)))
                    .collect(Collectors.toList());
            model.addAttribute("buscar", buscar);
        }
        model.addAttribute("listaUsuario", lista);
        return "usuario/listaUsuario";
    }

    @GetMapping("/nuevousuario")
    public String registrarUsuario(Model model) {
        Usuario usuario = new Usuario();
        usuario.setRol("ROLE_ESTUDIANTE");
        usuario.setTipoUsuario("ESTUDIANTE");
        model.addAttribute("usuario", usuario);
        return "usuario/formUsuario";
    }

    @GetMapping("/editar/{id}")
    public String editarUsuario(@PathVariable("id") Long id, Model model) {
        Usuario usuario = usuarioService.buscarUsuarioPorId(id);
        if (usuario != null) {
            model.addAttribute("usuario", usuario);
            return "usuario/formUsuario";
        }
        return "redirect:/usuario/listausuario";
    }

    @PostMapping("/guardar")
    public String guardarUsuario(@ModelAttribute("usuario") Usuario usuario, 
                                 @RequestParam(value = "password", required = false) String password,
                                 @RequestParam(value = "archivoImagen", required = false) MultipartFile multiPart, 
                                 RedirectAttributes attributes) {
        
        // 👇 CORRECCIÓN: Asignar el password del formulario
        if (password != null && !password.trim().isEmpty()) {
            usuario.setPassword(password);
        }

        if (multiPart != null && !multiPart.isEmpty()) {
            String nombreImagen = Utilerias.guardarArchivo(multiPart, ruta);
            if (nombreImagen != null) {
                usuario.setFotografia(nombreImagen);
            }
        }
        
        try {
            usuarioService.guardarUsuario(usuario);
            attributes.addFlashAttribute("msg", "Usuario guardado correctamente.");
        } catch (Exception e) {
            attributes.addFlashAttribute("error", "Error al guardar usuario: " + e.getMessage());
        }
        return "redirect:/usuario/listausuario";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarUsuario(@PathVariable("id") Long id, RedirectAttributes attributes) {
        usuarioService.eliminarUsuario(id);
        attributes.addFlashAttribute("msg", "Usuario desactivado (estatus = 0).");
        return "redirect:/usuario/listausuario";
    }

    @GetMapping("/reactivar/{id}")
    public String reactivarUsuario(@PathVariable("id") Long id, RedirectAttributes attributes) {
        usuarioService.reactivarUsuario(id);
        attributes.addFlashAttribute("msg", "Usuario reactivado (estatus = 1).");
        return "redirect:/usuario/listausuario";
    }
}