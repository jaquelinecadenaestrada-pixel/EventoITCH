package evento.itch.controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import evento.itch.model.Agenda;
import evento.itch.model.Evento;
import evento.itch.service.IAgendaService;
import evento.itch.service.IEventoService;

@Controller
public class InicioController {

    @Autowired private IEventoService eventoService;
    @Autowired private IAgendaService agendaService;

    @GetMapping("/")
    public String mostrarInicio(Model model) {
        LocalDate hoy = LocalDate.now();
        
        List<Evento> eventosPublicos = eventoService.buscarTodosEventos().stream()
                .filter(e -> !"CANCELADO".equals(e.getEstado()) && !"FINALIZADO".equals(e.getEstado()))
                .filter(e -> e.getFechaFin() != null && !e.getFechaFin().isBefore(hoy))
                .collect(Collectors.toList());

        Map<Long, Agenda> agendasPorEvento = new HashMap<>();
        for (Agenda a : agendaService.buscarTodasAgendas()) {
            if (a.getEvento() != null && a.getEstatus() == 1) {
                agendasPorEvento.putIfAbsent(a.getEvento().getId(), a);
            }
        }

        model.addAttribute("eventos", eventosPublicos);
        model.addAttribute("agendasMap", agendasPorEvento);
        
        return "inicio";
    }

    @GetMapping("/login")
    public String mostrarLogin() {
        return "login";
    }
}