package evento.itch.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import evento.itch.model.Reporte;

public interface IReporteService {
    List<Reporte> buscarTodosReportes();
    Reporte buscarReportePorId(Long id);
    Reporte generarReporteAsistencia(Long eventoId);
    Reporte generarReporteParticipacion();
    Reporte generarReporteCategorias();
    Reporte generarReporteFiltrado(LocalDate fechaInicio, LocalDate fechaFin, Long eventoId);
    void guardarReporte(Reporte reporte);
    void eliminarReporte(Long id);

    // Métodos para las gráficas dinámicas
    Map<String, Long> obtenerDatosGrafica(Long eventoId);
    Map<String, Long> obtenerDatosGraficaCategorias();
}