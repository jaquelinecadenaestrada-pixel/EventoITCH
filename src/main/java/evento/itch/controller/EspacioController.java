package evento.itch.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import evento.itch.model.Agenda;
import evento.itch.model.Espacio;
import evento.itch.service.IAgendaService;
import evento.itch.service.IEspacioService;
import evento.itch.util.Utilerias;

@Controller
@RequestMapping("/espacio")
public class EspacioController {

    @Autowired
    private IEspacioService espacioService;
    
    @Autowired
    private IAgendaService agendaService;

    @Value("${upload.path}")
    private String ruta;

    @GetMapping("/listaespacio")
    public String mostrarListaEspacio(Model model) {
        model.addAttribute("listaEspacio", espacioService.buscarTodosLosEspacios());
        return "espacio/listaEspacio";
    }

    @GetMapping("/nuevoespacio")
    public String registrarEspacio(Model model) {
        model.addAttribute("espacio", new Espacio());
        return "espacio/formEspacio";
    }

    @GetMapping("/editar/{id}")
    public String editarEspacio(@PathVariable("id") Long id, Model model) {
        model.addAttribute("espacio", espacioService.buscarEspacioPorId(id));
        return "espacio/formEspacio";
    }

    @PostMapping("/guardar")
    public String guardarEspacio(Espacio espacio, 
                                 @RequestParam(value = "archivoImagen", required = false) MultipartFile multiPart,
                                 RedirectAttributes attributes) {
        
        // VALIDACIÓN: No poner en mantenimiento si tiene eventos futuros
        if ("MANTENIMIENTO".equals(espacio.getEstado()) && espacio.getId() != null) {
            LocalDate hoy = LocalDate.now();
            for (Agenda a : agendaService.buscarTodasAgendas()) {
                if (a.getEspacio() != null && a.getEspacio().getId().equals(espacio.getId())
                    && a.getEstatus() == 1 && !a.getFecha().isBefore(hoy)) {
                    attributes.addFlashAttribute("error", "No se puede poner en mantenimiento: tiene eventos futuros programados.");
                    return "redirect:/espacio/listaespacio";
                }
            }
        }

        if (multiPart != null && !multiPart.isEmpty()) {
            String nombreImagen = Utilerias.guardarArchivo(multiPart, ruta);
            if (nombreImagen != null) {
                espacio.setFotoLugar(nombreImagen);
            }
        }
        
        espacioService.guardarEspacio(espacio);
        attributes.addFlashAttribute("msg", "Espacio guardado correctamente");
        return "redirect:/espacio/listaespacio";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarEspacio(@PathVariable("id") Long id, RedirectAttributes attributes) {
        espacioService.eliminarEspacio(id);
        attributes.addFlashAttribute("msg", "Espacio desactivado (estatus = 0)");
        return "redirect:/espacio/listaespacio";
    }

    @GetMapping("/reactivar/{id}")
    public String reactivarEspacio(@PathVariable("id") Long id, RedirectAttributes attributes) {
        espacioService.reactivarEspacio(id);
        attributes.addFlashAttribute("msg", "Espacio reactivado (estatus = 1)");
        return "redirect:/espacio/listaespacio";
    }
}