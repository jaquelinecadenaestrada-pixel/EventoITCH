package evento.itch.service.jpa;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import evento.itch.model.Categoria;
import evento.itch.model.Evento;
import evento.itch.model.Reporte;
import evento.itch.repository.ReporteRepository;
import evento.itch.service.*;

@Service
@Primary
public class ReporteServiceJpa implements IReporteService {

    @Autowired private ReporteRepository repoReporte;
    @Autowired private IEventoService eventoService;
    @Autowired private ICategoriaService categoriaService;

    @Override
    public List<Reporte> buscarTodosReportes() {
        return repoReporte.findByEstatusOrderByFechaGeneracionDesc(1);
    }

    @Override
    public Reporte buscarReportePorId(Long id) {
        return repoReporte.findById(id).orElse(null);
    }

    @Override
    public Map<String, Long> obtenerDatosGrafica(Long eventoId) {
        Map<String, Long> datos = new HashMap<>();
        if (eventoId != null && eventoId > 0) {
            datos.put("Inscritos", repoReporte.countInscritosPorEvento(eventoId));
            datos.put("Asistencias", repoReporte.countAsistenciasPorEvento(eventoId));
        } else {
            datos.put("Inscritos", repoReporte.countInscritosGlobal());
            datos.put("Asistencias", repoReporte.countAsistenciasGlobal());
        }
        return datos;
    }

    @Override
    public Map<String, Long> obtenerDatosGraficaCategorias() {
        Map<String, Long> datos = new HashMap<>();
        List<Categoria> categorias = categoriaService.buscarTodasLasCategorias();
        List<Evento> todosLosEventos = eventoService.buscarTodosEventos();

        for (Categoria cat : categorias) {
            long count = todosLosEventos.stream()
                    .filter(e -> e.getCategoria() != null && e.getCategoria().getId().equals(cat.getId()))
                    .count();
            if (count > 0) {
                datos.put(cat.getNombre(), count);
            }
        }
        return datos;
    }

    @Override
    public Reporte generarReporteFiltrado(LocalDate fechaInicio, LocalDate fechaFin, Long eventoId) {
        LocalDateTime inicio = fechaInicio.atStartOfDay();
        LocalDateTime fin = fechaFin.atTime(LocalTime.MAX);
        
        Long totalInscritos = 0L;
        Long totalAsistencias = 0L;
        String nombreEvento = "Todos los eventos";

        if (eventoId != null) {
            Evento evento = eventoService.buscarEventoPorId(eventoId);
            if (evento != null) nombreEvento = evento.getTitulo();
            totalInscritos = repoReporte.countInscritosPorEvento(eventoId);
            totalAsistencias = repoReporte.countAsistenciasPorEvento(eventoId);
        } else {
            totalInscritos = repoReporte.countInscripcionesPorRango(inicio, fin);
            totalAsistencias = repoReporte.countAsistenciasPorRango(inicio, fin);
        }
        
        String resumen = "Evento: " + nombreEvento + 
                         " | Periodo: " + fechaInicio + " al " + fechaFin + 
                         " | Inscritos: " + totalInscritos + 
                         " | Asistencias: " + totalAsistencias;

        Reporte reporte = new Reporte();
        reporte.setTipoReporte("FILTRADO");
        reporte.setParametrosFiltro("Fechas: " + fechaInicio + " a " + fechaFin + (eventoId != null ? " | Evento ID: " + eventoId : ""));
        reporte.setFechaGeneracion(LocalDateTime.now());
        reporte.setDatosResumen(resumen);
        repoReporte.save(reporte);
        return reporte;
    }

    @Override
    public Reporte generarReporteAsistencia(Long eventoId) {
        Evento evento = eventoService.buscarEventoPorId(eventoId);
        if (evento == null) return null;

        long inscritos = repoReporte.countInscritosPorEvento(eventoId);
        long asistencias = repoReporte.countAsistenciasPorEvento(eventoId);

        String resumen = "Evento: " + evento.getTitulo() + " | Inscritos: " + inscritos +
                " | Asistencias: " + asistencias + " | Porcentaje: " + (inscritos > 0 ? (asistencias * 100 / inscritos) : 0) + "%";

        Reporte reporte = new Reporte();
        reporte.setTipoReporte("ASISTENCIA");
        reporte.setParametrosFiltro("eventoId=" + eventoId);
        reporte.setFechaGeneracion(LocalDateTime.now());
        reporte.setDatosResumen(resumen);
        repoReporte.save(reporte);
        return reporte;
    }

    @Override
    public Reporte generarReporteParticipacion() {
        long totalInscripciones = repoReporte.countInscritosGlobal();
        long totalAsistencias = repoReporte.countAsistenciasGlobal();
        
        String resumen = "Total Inscripciones Globales: " + totalInscripciones + " | Total Asistencias Globales: " + totalAsistencias;

        Reporte reporte = new Reporte();
        reporte.setTipoReporte("PARTICIPACION_GLOBAL");
        reporte.setParametrosFiltro("global");
        reporte.setFechaGeneracion(LocalDateTime.now());
        reporte.setDatosResumen(resumen);
        repoReporte.save(reporte);
        return reporte;
    }

    @Override
    public Reporte generarReporteCategorias() {
        List<Categoria> categorias = categoriaService.buscarTodasLasCategorias();
        List<Evento> todosLosEventos = eventoService.buscarTodosEventos();
        
        long totalEventos = todosLosEventos.size();
        StringBuilder resumen = new StringBuilder("Eventos por Categoría (Total: " + totalEventos + "):\n");
        
        for (Categoria cat : categorias) {
            long eventosEnCategoria = todosLosEventos.stream()
                    .filter(e -> e.getCategoria() != null && e.getCategoria().getId().equals(cat.getId()))
                    .count();
            if (eventosEnCategoria > 0) {
                long porcentaje = totalEventos > 0 ? (eventosEnCategoria * 100 / totalEventos) : 0;
                resumen.append("- ").append(cat.getNombre()).append(": ").append(eventosEnCategoria)
                       .append(" (").append(porcentaje).append("%)\n");
            }
        }

        Reporte reporte = new Reporte();
        reporte.setTipoReporte("ESTADISTICA_CATEGORIAS");
        reporte.setParametrosFiltro("categorias");
        reporte.setFechaGeneracion(LocalDateTime.now());
        reporte.setDatosResumen(resumen.toString());
        repoReporte.save(reporte);
        return reporte;
    }

    @Override
    public void guardarReporte(Reporte reporte) {
        repoReporte.save(reporte);
    }

    @Override
    public void eliminarReporte(Long id) {
        Reporte r = repoReporte.findById(id).orElse(null);
        if (r != null) { 
            r.setEstatus(0);
            repoReporte.save(r); 
        }
    }
}