package evento.itch.controller;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import evento.itch.model.Agenda;
import evento.itch.model.Categoria;
import evento.itch.model.Espacio;
import evento.itch.model.Evento;
import evento.itch.model.Inscripcion;
import evento.itch.service.IAgendaService;
import evento.itch.service.ICategoriaService;
import evento.itch.service.IEspacioService;
import evento.itch.service.IEventoService;
import evento.itch.service.IInscripcionService;
import evento.itch.service.INotificacionService;

@Controller
@RequestMapping("/evento")
public class EventoController {

    @Autowired private IEventoService eventoService;
    @Autowired private ICategoriaService categoriaService;
    @Autowired private IEspacioService espacioService;
    @Autowired private IAgendaService agendaService;
    @Autowired private IInscripcionService inscripcionService;
    @Autowired private INotificacionService notificacionService;

    @GetMapping("/listaevento")
    public String mostrarListaEvento(@RequestParam(value = "buscar", required = false) String buscar, 
                                     Model model, Authentication auth) {
        boolean esEstudiante = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ESTUDIANTE"));
        model.addAttribute("esEstudiante", esEstudiante);

        List<Evento> lista = eventoService.buscarTodosEventos();

        if (buscar != null && !buscar.trim().isEmpty()) {
            lista = lista.stream()
                    .filter(e -> e.getTitulo() != null && e.getTitulo().toLowerCase().contains(buscar.toLowerCase()))
                    .collect(Collectors.toList());
            model.addAttribute("buscar", buscar);
        }

        model.addAttribute("listaEvento", lista);
        return "evento/listaEvento";
    }

    @GetMapping("/nuevoevento")
    public String registrarEvento(Model model) {
        Evento evento = new Evento();
        evento.setFechaInicio(LocalDate.now());
        evento.setFechaFin(LocalDate.now());

        model.addAttribute("evento", evento);
        model.addAttribute("categorias", categoriaService.buscarTodasCategoria());
        model.addAttribute("espacios", espacioService.buscarTodosEspacios());
        model.addAttribute("horaInicio", "");
        model.addAttribute("horaFin", "");
        return "evento/formEvento";
    }

    @GetMapping("/editar/{id}")
    public String editarEvento(@PathVariable("id") Long id, Model model, RedirectAttributes attributes) {
        Evento evento = eventoService.buscarEventoPorId(id);
        if (evento == null) {
            attributes.addFlashAttribute("error", "El evento no existe.");
            return "redirect:/evento/listaevento";
        }

        model.addAttribute("evento", evento);
        model.addAttribute("categorias", categoriaService.buscarTodasCategoria());
        model.addAttribute("espacios", espacioService.buscarTodosEspacios());

        String hInicio = "";
        String hFin = "";
        for (Agenda a : agendaService.buscarTodasAgendas()) {
            if (a.getEvento() != null && id.equals(a.getEvento().getId()) && a.getEstatus() == 1) {
                if (a.getHoraInicio() != null) hInicio = a.getHoraInicio().toString();
                if (a.getHoraFin() != null) hFin = a.getHoraFin().toString();
                break;
            }
        }

        model.addAttribute("horaInicio", hInicio);
        model.addAttribute("horaFin", hFin);
        return "evento/formEvento";
    }

    @PostMapping("/guardar")
    @Transactional
    public String guardarEvento(Evento evento,
                                @RequestParam(value = "horaInicio", required = false) String horaInicioStr,
                                @RequestParam(value = "horaFin", required = false) String horaFinStr,
                                Model model,
                                RedirectAttributes attributes) {

        Consumer<String> volverAlFormulario = (mensajeError) -> {
            model.addAttribute("errorGeneral", mensajeError);
            model.addAttribute("evento", evento);
            model.addAttribute("categorias", categoriaService.buscarTodasCategoria());
            model.addAttribute("espacios", espacioService.buscarTodosEspacios());
            model.addAttribute("horaInicio", horaInicioStr != null ? horaInicioStr : "");
            model.addAttribute("horaFin", horaFinStr != null ? horaFinStr : "");
        };

        if (evento.getTitulo() == null || evento.getTitulo().trim().isEmpty()) {
            volverAlFormulario.accept("El título del evento es obligatorio.");
            return "evento/formEvento";
        }

        // 1. VALIDACIÓN DE CUPO NEGATIVO
        if (evento.getCupoMaximo() == null || evento.getCupoMaximo() <= 0) {
            volverAlFormulario.accept("El cupo máximo debe ser mayor a 0.");
            return "evento/formEvento";
        }

        if (evento.getEspacio() == null || evento.getEspacio().getId() == null ||
            evento.getCategoria() == null || evento.getCategoria().getId() == null ||
            horaInicioStr == null || horaInicioStr.isBlank() ||
            horaFinStr == null || horaFinStr.isBlank()) {
            volverAlFormulario.accept("Faltan datos obligatorios (espacio, categoría u horas).");
            return "evento/formEvento";
        }

        LocalTime horaInicio;
        LocalTime horaFin;
        try {
            horaInicio = LocalTime.parse(horaInicioStr);
            horaFin = LocalTime.parse(horaFinStr);
        } catch (DateTimeParseException ex) {
            volverAlFormulario.accept("El formato de las horas no es válido.");
            return "evento/formEvento";
        }

        if (!horaFin.isAfter(horaInicio)) {
            volverAlFormulario.accept("La hora de fin debe ser posterior a la hora de inicio.");
            return "evento/formEvento";
        }

        boolean esEdicion = evento.getId() != null;
        Evento eventoOriginal = esEdicion ? eventoService.buscarEventoPorId(evento.getId()) : null;

        LocalDate hoy = LocalDate.now();
        if (evento.getFechaInicio() == null || evento.getFechaFin() == null) {
            volverAlFormulario.accept("Debes indicar la fecha de inicio y la fecha de fin.");
            return "evento/formEvento";
        }

        if (evento.getFechaFin().isBefore(evento.getFechaInicio())) {
            volverAlFormulario.accept("La fecha de fin no puede ser anterior a la fecha de inicio.");
            return "evento/formEvento";
        }

        // 2. VALIDACIÓN DE FECHAS ANTIGUAS AL EDITAR
        if (esEdicion && eventoOriginal != null) {
            if (!eventoOriginal.getFechaInicio().isBefore(hoy)) {
                if (evento.getFechaInicio().isBefore(hoy)) {
                    volverAlFormulario.accept("❌ La fecha de inicio no puede ser en el pasado.");
                    return "evento/formEvento";
                }
            }
        } else if (!esEdicion && evento.getFechaInicio().isBefore(hoy)) {
            volverAlFormulario.accept("La fecha de inicio no puede ser anterior a hoy.");
            return "evento/formEvento";
        }

        boolean permiteFinde = Boolean.TRUE.equals(evento.getPermiteFinDeSemana());
        if (!permiteFinde) {
            LocalDate fechaCheck = evento.getFechaInicio();
            while (!fechaCheck.isAfter(evento.getFechaFin())) {
                if (fechaCheck.getDayOfWeek() == DayOfWeek.SATURDAY || fechaCheck.getDayOfWeek() == DayOfWeek.SUNDAY) {
                    volverAlFormulario.accept("❌ No se pueden programar eventos en sábados ni domingos. Si eres Administrador, marca la casilla de excepción.");
                    return "evento/formEvento";
                }
                fechaCheck = fechaCheck.plusDays(1);
            }
        }

        Espacio espacio = espacioService.buscarEspacioPorId(evento.getEspacio().getId());
        if (espacio == null || !"DISPONIBLE".equals(espacio.getEstado())) {
            volverAlFormulario.accept("El espacio está en mantenimiento o no está disponible.");
            return "evento/formEvento";
        }

        Categoria categoria = categoriaService.buscarCategoriaPorId(evento.getCategoria().getId());
        if (categoria == null) {
            volverAlFormulario.accept("La categoría seleccionada no existe.");
            return "evento/formEvento";
        }

        evento.setTitulo(evento.getTitulo().trim());
        evento.setEspacio(espacio);
        evento.setCategoria(categoria);

        for (Evento ev : eventoService.buscarTodosEventos()) {
            if (evento.getId() != null && ev.getId().equals(evento.getId())) continue;
            if (ev.getTitulo() != null && ev.getTitulo().equalsIgnoreCase(evento.getTitulo())) {
                volverAlFormulario.accept("Ya existe un evento con ese nombre.");
                return "evento/formEvento";
            }
        }

        Long eventoActualId = evento.getId();
        List<Agenda> agendasExistentes = agendaService.buscarTodasAgendas();

        LocalDate fechaChequeo = evento.getFechaInicio();
        while (!fechaChequeo.isAfter(evento.getFechaFin())) {

            Agenda conflictoEspacio = agendaService.buscarTraslape(
                    espacio.getId(), fechaChequeo, horaInicio, horaFin, eventoActualId);
            if (conflictoEspacio != null) {
                String nombreConflicto = conflictoEspacio.getEvento() != null
                        ? conflictoEspacio.getEvento().getTitulo()
                        : "otro evento";
                volverAlFormulario.accept("❌ El espacio '" + espacio.getNombre() + "' ya está ocupado el "
                        + fechaChequeo + " de " + conflictoEspacio.getHoraInicio() + " a "
                        + conflictoEspacio.getHoraFin() + " por '" + nombreConflicto + "'.");
                return "evento/formEvento";
            }

            for (Agenda ag : agendasExistentes) {
                if (ag.getEstatus() != 1 || ag.getFecha() == null
                        || ag.getHoraInicio() == null || ag.getHoraFin() == null) {
                    continue;
                }

                if (eventoActualId != null && ag.getEvento() != null
                        && eventoActualId.equals(ag.getEvento().getId())) {
                    continue;
                }

                boolean mismoDia = fechaChequeo.equals(ag.getFecha());
                boolean seCruzanHoras = horaInicio.isBefore(ag.getHoraFin())
                        && horaFin.isAfter(ag.getHoraInicio());

                if (mismoDia && seCruzanHoras) {
                    String nombreEvento = ag.getEvento() != null
                            ? ag.getEvento().getTitulo()
                            : "otro evento";
                    volverAlFormulario.accept("❌ Ya existe el evento '" + nombreEvento + "' el "
                            + fechaChequeo + " entre " + ag.getHoraInicio() + " y "
                            + ag.getHoraFin() + ".");
                    return "evento/formEvento";
                }
            }

            fechaChequeo = fechaChequeo.plusDays(1);
        }

        eventoService.guardarEvento(evento);

        if (esEdicion) {
            for (Agenda a : agendasExistentes) {
                if (a.getEvento() != null && evento.getId().equals(a.getEvento().getId())) {
                    agendaService.eliminarAgenda(a.getId());
                }
            }
        }

        LocalDate fechaIterador = evento.getFechaInicio();
        while (!fechaIterador.isAfter(evento.getFechaFin())) {
            Agenda nuevaAgenda = new Agenda();
            nuevaAgenda.setEvento(evento);
            nuevaAgenda.setEspacio(espacio);
            nuevaAgenda.setFecha(fechaIterador);
            nuevaAgenda.setHoraInicio(horaInicio);
            nuevaAgenda.setHoraFin(horaFin);
            nuevaAgenda.setEstadoDisponibilidad("OCUPADO");
            nuevaAgenda.setEstatus(1);
            agendaService.guardarAgenda(nuevaAgenda);

            fechaIterador = fechaIterador.plusDays(1);
        }

        if (esEdicion && eventoOriginal != null) {
            if ("CANCELADO".equals(evento.getEstado()) && !"CANCELADO".equals(eventoOriginal.getEstado())) {
                notificarEstudiantes(evento.getId(), "Evento Cancelado: " + evento.getTitulo(),
                        "El evento ha sido cancelado.");
            } else {
                Long espacioAnteriorId = eventoOriginal.getEspacio() != null ? eventoOriginal.getEspacio().getId() : null;
                if (espacioAnteriorId != null && !espacioAnteriorId.equals(espacio.getId())) {
                    notificarEstudiantes(evento.getId(), "Cambio de Ubicación: " + evento.getTitulo(),
                            "El evento ahora se realizará en: " + espacio.getNombre() + " (" + espacio.getUbicacionFisica() + ").");
                }

                boolean cambioFecha = (eventoOriginal.getFechaInicio() != null && !eventoOriginal.getFechaInicio().equals(evento.getFechaInicio())) ||
                                     (eventoOriginal.getFechaFin() != null && !eventoOriginal.getFechaFin().equals(evento.getFechaFin()));
                if (cambioFecha) {
                    notificarEstudiantes(evento.getId(), "Cambio de Fecha (Reprogramado): " + evento.getTitulo(),
                            "El evento ha cambiado de fecha. Ahora es del " + evento.getFechaInicio() + " al " + evento.getFechaFin() + ".");
                }
            }
        }

        attributes.addFlashAttribute("msg", "Evento guardado correctamente.");
        return "redirect:/evento/listaevento";
    }

    private void notificarEstudiantes(Long eventoId, String titulo, String mensaje) {
        List<Inscripcion> inscripciones = inscripcionService.buscarTodasInscripciones();
        for (Inscripcion i : inscripciones) {
            if (i.getEvento() != null && eventoId.equals(i.getEvento().getId()) &&
                "INSCRITO".equals(i.getEstado()) &&
                i.getEstatus() == 1 &&
                i.getEstudiante() != null && i.getEstudiante().getId() != null) {
                notificacionService.enviarNotificacion(i.getEstudiante().getId(), titulo, mensaje, "SISTEMA");
            }
        }
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarEvento(@PathVariable("id") Long id, RedirectAttributes attributes) {
        eventoService.eliminarEvento(id);
        attributes.addFlashAttribute("msg", "Evento desactivado correctamente.");
        return "redirect:/evento/listaevento";
    }

    // 3. CANCELACIÓN EN CASCADA
    @GetMapping("/cancelar/{id}")
    @Transactional
    public String cancelarEvento(@PathVariable("id") Long id, RedirectAttributes attributes) {
        Evento evento = eventoService.buscarEventoPorId(id);
        if (evento != null) {
            evento.setEstado("CANCELADO");
            eventoService.guardarEvento(evento);

            for (Agenda a : agendaService.buscarTodasAgendas()) {
                if (a.getEvento() != null && id.equals(a.getEvento().getId()) && a.getEstatus() == 1) {
                    a.setEstatus(0);
                    agendaService.guardarAgenda(a);
                }
            }

            // Cancelar inscripciones automáticamente
            for (Inscripcion i : inscripcionService.buscarTodasInscripciones()) {
                if (i.getEvento() != null && id.equals(i.getEvento().getId()) && i.getEstatus() == 1) {
                    i.setEstado("CANCELADO");
                    inscripcionService.guardarInscripcion(i);
                }
            }

            notificarEstudiantes(evento.getId(), "Evento Cancelado: " + evento.getTitulo(),
                    "El evento ha sido cancelado.");
            attributes.addFlashAttribute("msg", "Evento cancelado, inscripciones anuladas y notificaciones enviadas.");
        }
        return "redirect:/evento/listaevento";
    }

    @GetMapping("/mantener/{id}")
    public String mantenerEvento(@PathVariable("id") Long id, RedirectAttributes attributes) {
        Evento evento = eventoService.buscarEventoPorId(id);
        if (evento != null) {
            evento.setEstado("MANTENIDO");
            eventoService.guardarEvento(evento);
            attributes.addFlashAttribute("msg", "Evento marcado como MANTENIDO a pesar del clima.");
        }
        return "redirect:/evento/listaevento";
    }
}