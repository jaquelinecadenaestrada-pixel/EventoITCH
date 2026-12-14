package evento.itch.controller;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import evento.itch.model.Evento;
import evento.itch.model.Inscripcion;
import evento.itch.model.Usuario;
import evento.itch.service.IAsistenciaService;
import evento.itch.service.IEventoService;
import evento.itch.service.IInscripcionService;
import evento.itch.service.IUsuarioService;

@Controller
@RequestMapping("/inscripcion")
public class InscripcionController {

    @Autowired private IInscripcionService inscripcionService;
    @Autowired private IEventoService eventoService;
    @Autowired private IUsuarioService usuarioService;
    @Autowired private IAsistenciaService asistenciaService;

    private boolean tieneRol(Authentication auth, String rol) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> rol.equals(a.getAuthority()));
    }

    private boolean esStaff(Authentication auth) {
        return tieneRol(auth, "ROLE_ADMINISTRADOR") || tieneRol(auth, "ROLE_ORGANIZADOR") || tieneRol(auth, "ROLE_DOCENTE");
    }

    @GetMapping("/listainscripcion")
    public String mostrarListaInscripcion(@RequestParam(value = "buscar", required = false) String buscar,
                                          @RequestParam(value = "organizadorBuscar", required = false) String organizadorBuscar,
                                          @RequestParam(value = "fechaInicio", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                          @RequestParam(value = "fechaFin", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
                                          Model model, Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return "redirect:/login";

        boolean esAdmin = tieneRol(auth, "ROLE_ADMINISTRADOR");
        boolean esOrganizador = tieneRol(auth, "ROLE_ORGANIZADOR");
        boolean esDocente = tieneRol(auth, "ROLE_DOCENTE");
        boolean esInvitado = tieneRol(auth, "ROLE_INVITADO");
        boolean esEstudiante = tieneRol(auth, "ROLE_ESTUDIANTE");

        Usuario userLogueado = usuarioService.buscarPorUsername(auth.getName());
        List<Inscripcion> lista;

        if (esAdmin) {
            lista = inscripcionService.buscarTodasInscripciones();
        } else if (esOrganizador || esDocente) {
            lista = inscripcionService.buscarTodasInscripciones().stream()
                    .filter(i -> i.getEvento() != null && i.getEvento().getOrganizador() != null 
                              && userLogueado != null
                              && i.getEvento().getOrganizador().equalsIgnoreCase(userLogueado.getNombre() + " " + userLogueado.getApellidos()))
                    .collect(Collectors.toList());
        } else {
            if (userLogueado != null && userLogueado.getId() != null) {
                Long miId = userLogueado.getId();
                lista = inscripcionService.buscarTodasInscripciones().stream()
                        .filter(i -> i.getEstudiante() != null && miId.equals(i.getEstudiante().getId()))
                        .collect(Collectors.toList());
            } else {
                lista = List.of();
            }
        }

        if (esAdmin && organizadorBuscar != null && !organizadorBuscar.trim().isEmpty()) {
            String bOrg = organizadorBuscar.toLowerCase();
            lista = lista.stream()
                    .filter(i -> i.getEvento() != null && i.getEvento().getOrganizador() != null && i.getEvento().getOrganizador().toLowerCase().contains(bOrg))
                    .collect(Collectors.toList());
            model.addAttribute("organizadorBuscar", organizadorBuscar);
        }

        if (buscar != null && !buscar.trim().isEmpty()) {
            String b = buscar.toLowerCase();
            lista = lista.stream()
                    .filter(i -> (i.getEvento() != null && i.getEvento().getTitulo() != null && i.getEvento().getTitulo().toLowerCase().contains(b)) ||
                                 (i.getEstudiante() != null && 
                                  ((i.getEstudiante().getNombre() != null && i.getEstudiante().getNombre().toLowerCase().contains(b)) ||
                                   (i.getEstudiante().getApellidos() != null && i.getEstudiante().getApellidos().toLowerCase().contains(b)) ||
                                   (i.getEstudiante().getNumeroControlOrfc() != null && i.getEstudiante().getNumeroControlOrfc().toLowerCase().contains(b)))))
                    .collect(Collectors.toList());
            model.addAttribute("buscar", buscar);
        }

        // FILTROS DE FECHA
        if (fechaInicio != null) {
            lista = lista.stream()
                    .filter(i -> i.getEvento() != null && i.getEvento().getFechaInicio() != null 
                              && !i.getEvento().getFechaInicio().isBefore(fechaInicio))
                    .collect(Collectors.toList());
            model.addAttribute("fechaInicio", fechaInicio);
        }
        if (fechaFin != null) {
            lista = lista.stream()
                    .filter(i -> i.getEvento() != null && i.getEvento().getFechaFin() != null 
                              && !i.getEvento().getFechaFin().isAfter(fechaFin))
                    .collect(Collectors.toList());
            model.addAttribute("fechaFin", fechaFin);
        }

        LocalDate hoy = LocalDate.now();

        // DIVIDIR EN FUTURAS Y PASADAS
        List<Inscripcion> futuras = lista.stream()
                .filter(i -> i.getEvento() != null && i.getEvento().getFechaFin() != null 
                          && !i.getEvento().getFechaFin().isBefore(hoy))
                .sorted(Comparator.comparing(i -> i.getEvento().getFechaInicio()))
                .collect(Collectors.toList());

        List<Inscripcion> pasadas = lista.stream()
                .filter(i -> i.getEvento() != null && i.getEvento().getFechaFin() != null 
                          && i.getEvento().getFechaFin().isBefore(hoy))
                .sorted((a, b) -> b.getEvento().getFechaFin().compareTo(a.getEvento().getFechaFin()))
                .collect(Collectors.toList());

        Set<Long> inscripcionesConAsistencia = asistenciaService.buscarTodasAsistencias().stream()
                .filter(a -> a.getInscripcion() != null && a.getEstatus() == 1)
                .map(a -> a.getInscripcion().getId())
                .collect(Collectors.toSet());

        model.addAttribute("esAdmin", esAdmin);
        model.addAttribute("esStaff", esAdmin || esOrganizador || esDocente);
        model.addAttribute("esEstudianteOInvitado", esEstudiante || esInvitado);
        model.addAttribute("esDocente", esDocente);
        model.addAttribute("esInvitado", esInvitado);
        
        model.addAttribute("listaInscripcionFuturas", futuras);
        model.addAttribute("listaInscripcionPasadas", pasadas);
        model.addAttribute("inscripcionesConAsistencia", inscripcionesConAsistencia);
        
        return "inscripcion/listaInscripcion";
    }

    @GetMapping("/nuevainscripcion")
    public String registrarInscripcion(@RequestParam(value = "eventoId", required = false) Long eventoId,
                                       Model model, Authentication auth, RedirectAttributes attributes) {
        if (auth == null || !auth.isAuthenticated()) return "redirect:/login";

        boolean staff = esStaff(auth);
        boolean estudiante = tieneRol(auth, "ROLE_ESTUDIANTE");
        boolean invitado = tieneRol(auth, "ROLE_INVITADO");

        if (!staff && !estudiante && !invitado) {
            attributes.addFlashAttribute("error", "No tienes permiso para inscribirte.");
            return "redirect:/inscripcion/listainscripcion";
        }

        Usuario usuarioActual = usuarioService.buscarPorUsername(auth.getName());

        model.addAttribute("inscripcion", new Inscripcion());
        model.addAttribute("eventos", eventoService.buscarTodosEventos());
        model.addAttribute("esStaff", staff);
        model.addAttribute("usuarioActual", usuarioActual);

        if (eventoId != null && !staff) {
            Evento evento = eventoService.buscarEventoPorId(eventoId);
            if (evento != null && evento.getEstatus() == 1
                    && !"CANCELADO".equals(evento.getEstado())
                    && !"FINALIZADO".equals(evento.getEstado())) {
                model.addAttribute("eventoPreseleccionado", evento);
            }
        }

        if (staff) {
            List<Usuario> elegibles = usuarioService.buscarTodosLosUsuarios().stream()
                .filter(u -> !"ADMINISTRADOR".equals(u.getTipoUsuario())) 
                .collect(Collectors.toList());
            model.addAttribute("estudiantes", elegibles);
        } else {
            model.addAttribute("estudiantes", List.of());
        }
        
        return "inscripcion/formInscripcion";
    }

    @PostMapping("/guardar")
    public String guardarInscripcion(@RequestParam("eventoId") Long eventoId,
                                     @RequestParam(value = "estudianteId", required = false) Long estudianteId,
                                     Authentication auth,
                                     RedirectAttributes attributes) {
        if (auth == null || !auth.isAuthenticated()) return "redirect:/login";

        boolean staff = esStaff(auth);
        boolean estudiante = tieneRol(auth, "ROLE_ESTUDIANTE");
        boolean invitado = tieneRol(auth, "ROLE_INVITADO");
        Long idAInscribir = estudianteId;

        if (!staff) {
            if (!estudiante && !invitado) {
                attributes.addFlashAttribute("error", "No tienes permiso para inscribirte.");
                return "redirect:/inscripcion/listainscripcion";
            }
            Usuario userLogueado = usuarioService.buscarPorUsername(auth.getName());
            if (userLogueado == null) {
                attributes.addFlashAttribute("error", "No se pudo identificar tu cuenta.");
                return "redirect:/inscripcion/listainscripcion";
            }
            idAInscribir = userLogueado.getId();
        }

        if (staff && idAInscribir == null) {
            attributes.addFlashAttribute("error", "Debes seleccionar un estudiante, docente o invitado.");
            return "redirect:/inscripcion/nuevainscripcion";
        }

        if (eventoId == null) {
            attributes.addFlashAttribute("error", "Debes seleccionar un evento válido.");
            return "redirect:/inscripcion/nuevainscripcion";
        }

        String resultado = inscripcionService.inscribirEstudiante(eventoId, idAInscribir);
        if ("OK".equals(resultado)) {
            if (invitado && !staff) {
                attributes.addFlashAttribute("msg", "Solicitud enviada. El organizador revisará tu inscripción.");
            } else {
                attributes.addFlashAttribute("msg", "Inscripción registrada correctamente.");
            }
        } else {
            attributes.addFlashAttribute("error", resultado);
        }
        return "redirect:/inscripcion/listainscripcion";
    }

    @GetMapping("/aprobar/{id}")
    public String aprobar(@PathVariable("id") Long id, Authentication auth, RedirectAttributes attributes) {
        if (esStaff(auth)) {
            inscripcionService.aprobarInscripcion(id);
            attributes.addFlashAttribute("msg", "Inscripción aprobada correctamente.");
        } else {
            attributes.addFlashAttribute("error", "Solo el organizador puede aprobar.");
        }
        return "redirect:/inscripcion/listainscripcion";
    }

    @GetMapping("/rechazar/{id}")
    public String rechazar(@PathVariable("id") Long id, Authentication auth, RedirectAttributes attributes) {
        if (esStaff(auth)) {
            inscripcionService.rechazarInscripcion(id);
            attributes.addFlashAttribute("msg", "Solicitud rechazada.");
        } else {
            attributes.addFlashAttribute("error", "Solo el organizador puede rechazar.");
        }
        return "redirect:/inscripcion/listainscripcion";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarInscripcion(@PathVariable("id") Long id, Authentication auth, RedirectAttributes attributes) {
        if (auth == null || !auth.isAuthenticated()) return "redirect:/login";

        boolean staff = esStaff(auth);

        if (!staff) {
            Usuario userLogueado = usuarioService.buscarPorUsername(auth.getName());
            Inscripcion inscripcion = inscripcionService.buscarInscripcionPorId(id);

            boolean esDuenio = inscripcion != null && inscripcion.getEstudiante() != null
                    && userLogueado != null && userLogueado.getId().equals(inscripcion.getEstudiante().getId());

            if (!esDuenio) {
                attributes.addFlashAttribute("error", "No tienes permiso para cancelar esta inscripción.");
                return "redirect:/inscripcion/listainscripcion";
            }
        }

        inscripcionService.eliminarInscripcion(id);
        attributes.addFlashAttribute("msg", "Inscripción cancelada.");
        return "redirect:/inscripcion/listainscripcion";
    }
}