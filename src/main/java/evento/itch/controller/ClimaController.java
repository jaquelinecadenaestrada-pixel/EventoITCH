package evento.itch.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import evento.itch.model.Clima;
import evento.itch.model.Evento;
import evento.itch.service.IClimaService;
import evento.itch.service.IEventoService;

@Controller
@RequestMapping("/clima")
public class ClimaController {

    @Autowired private IClimaService climaService;
    @Autowired private IEventoService eventoService;

    @GetMapping("/listaclima")
    public String mostrarListaClima(@RequestParam(value = "buscar", required = false) String buscar, Model model) {
        List<Clima> lista = climaService.buscarTodosLosClimas();
        if (buscar != null && !buscar.isEmpty()) {
            lista = lista.stream()
                    .filter(c -> c.getEvento() != null && c.getEvento().getTitulo().toLowerCase().contains(buscar.toLowerCase()))
                    .collect(Collectors.toList());
            model.addAttribute("buscar", buscar);
        }
        model.addAttribute("listaClima", lista);
        return "clima/listaClima";
    }

    @GetMapping("/consultar/{eventoId}")
    public String consultarClima(@PathVariable("eventoId") Long eventoId, RedirectAttributes attributes) {
        Evento evento = eventoService.buscarEventoPorId(eventoId);
        
        if (evento == null) {
            attributes.addFlashAttribute("error", "Evento no encontrado.");
            return "redirect:/evento/listaevento";
        }
        
        if (!Boolean.TRUE.equals(evento.getEsALAIreLibre())) {
            attributes.addFlashAttribute("error", "El clima solo aplica para eventos al aire libre.");
            return "redirect:/evento/listaevento";
        }

        if ("CANCELADO".equals(evento.getEstado()) || "FINALIZADO".equals(evento.getEstado())) {
            attributes.addFlashAttribute("error", "No puedes consultar el clima de un evento cancelado o finalizado.");
            return "redirect:/evento/listaevento";
        }

        Clima clima = climaService.consultarClimaYEvaluarRiesgo(evento, 17.55, -99.50, "Chilpancingo");
        
        if (clima != null) {
            if (Boolean.TRUE.equals(clima.getAlertaRiesgo())) {
                evento.setEstado("EN_RIESGO");
                eventoService.guardarEvento(evento);
                attributes.addFlashAttribute("msg", "⚠️ RIESGO: " + clima.getCondicionClimatica() + ". El evento se ha marcado EN RIESGO.");
            } else {
                attributes.addFlashAttribute("msg", "✅ Clima consultado: " + clima.getCondicionClimatica() + ". Sin riesgo.");
            }
        } else {
            attributes.addFlashAttribute("error", "No se pudo conectar con el servicio del clima.");
        }
        
        return "redirect:/evento/listaevento";
    }

    @PostMapping("/cancelar/{eventoId}")
    public String cancelarEventoPorClima(@PathVariable("eventoId") Long eventoId, RedirectAttributes attributes) {
        // Mantén tu lógica actual de cancelación aquí
        return "redirect:/evento/listaevento";
    }
}