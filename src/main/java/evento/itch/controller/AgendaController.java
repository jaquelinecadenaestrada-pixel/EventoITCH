package evento.itch.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import evento.itch.model.Agenda;
import evento.itch.model.Evento;
import evento.itch.service.IAgendaService;
import evento.itch.service.IEspacioService;
import evento.itch.service.IEventoService;

@Controller
@RequestMapping("/agenda")
public class AgendaController {

    @Autowired private IAgendaService agendaService;
    @Autowired private IEventoService eventoService;
    @Autowired private IEspacioService espacioService;

    // =========================================================
    // LISTAR AGENDA (Filtrando solo eventos vigentes)
    // =========================================================
    @GetMapping("/listaagenda")
    public String mostrarListaAgenda(Model model) {
        List<Agenda> todasLasAgendas = agendaService.buscarTodasAgendas();
        
        // Filtramos: Solo mostramos agendas cuyo evento NO esté cancelado o finalizado
        List<Agenda> agendasVigentes = todasLasAgendas.stream()
                .filter(a -> {
                    Evento ev = a.getEvento();
                    if (ev == null) return false;
                    
                    String estado = ev.getEstado();
                    // Mostrar solo si el evento está activo en el sistema
                    return !"CANCELADO".equals(estado) && !"FINALIZADO".equals(estado) && ev.getEstatus() == 1;
                })
                .collect(Collectors.toList());

        model.addAttribute("listaAgenda", agendasVigentes);
        return "agenda/listaAgenda";
    }

    // =========================================================
    // FORMULARIO NUEVA AGENDA
    // =========================================================
    @GetMapping("/nuevaagenda")
    public String mostrarFormulario(Model model) {
        model.addAttribute("agenda", new Agenda());
        model.addAttribute("eventos", eventoService.buscarTodosEventos());
        model.addAttribute("espacios", espacioService.buscarTodosEspacios());
        return "agenda/formAgenda";
    }

    // =========================================================
    // GUARDAR AGENDA CON VALIDACIÓN DE TRASLAPE
    // =========================================================
    @PostMapping("/guardar")
    public String guardarAgenda(Agenda agenda, 
                                @RequestParam("fechaStr") String fechaStr,
                                @RequestParam("horaInicioStr") String horaInicioStr,
                                @RequestParam("horaFinStr") String horaFinStr,
                                RedirectAttributes attributes) {
        
        LocalDate fecha = LocalDate.parse(fechaStr);
        LocalTime horaInicio = LocalTime.parse(horaInicioStr);
        LocalTime horaFin = LocalTime.parse(horaFinStr);

        agenda.setFecha(fecha);
        agenda.setHoraInicio(horaInicio);
        agenda.setHoraFin(horaFin);
        
        // Cargar las entidades completas
        agenda.setEvento(eventoService.buscarEventoPorId(agenda.getEvento().getId()));
        agenda.setEspacio(espacioService.buscarEspacioPorId(agenda.getEspacio().getId()));

        // VALIDACIÓN DE TRASLAPE 
        // 👇 CORREGIDO: Le agregamos el 'null' como último parámetro porque es una agenda nueva
        if (agendaService.existeTraslape(agenda.getEspacio().getId(), fecha, horaInicio, horaFin, null)) {
            attributes.addFlashAttribute("error", "El espacio ya está reservado en esa fecha y horario.");
            return "redirect:/agenda/nuevaagenda";
        }

        agendaService.guardarAgenda(agenda);
        attributes.addFlashAttribute("msg", "Agenda registrada correctamente.");
        return "redirect:/agenda/listaagenda";
    }

    // =========================================================
    // ELIMINAR AGENDA (Borrado Lógico)
    // =========================================================
    @GetMapping("/eliminar/{id}")
    public String eliminarAgenda(@PathVariable("id") Long id, RedirectAttributes attributes) {
        agendaService.eliminarAgenda(id);
        attributes.addFlashAttribute("msg", "Agenda eliminada correctamente.");
        return "redirect:/agenda/listaagenda";
    }
}