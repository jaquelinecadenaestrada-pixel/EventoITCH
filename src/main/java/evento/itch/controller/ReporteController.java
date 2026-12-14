package evento.itch.controller;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import evento.itch.model.Reporte;
import evento.itch.service.IReporteService;
import evento.itch.service.IEventoService;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Map;

@Controller
@RequestMapping("/reporte")
public class ReporteController {

    @Autowired private IReporteService reporteService;
    @Autowired private IEventoService eventoService;

    @GetMapping("/listareporte")
    public String mostrarListaReporte(Model model) {
        model.addAttribute("listaReporte", reporteService.buscarTodosReportes());
        model.addAttribute("eventos", eventoService.buscarTodosEventos());
        return "reporte/listaReporte";
    }

    @GetMapping("/datos-grafica")
    @ResponseBody
    public Map<String, Long> obtenerDatosGrafica(
            @RequestParam(value = "tipo", required = false, defaultValue = "asistencia") String tipo,
            @RequestParam(value = "eventoId", required = false) Long eventoId) {
        if ("categorias".equals(tipo)) {
            return reporteService.obtenerDatosGraficaCategorias();
        } else {
            return reporteService.obtenerDatosGrafica(eventoId);
        }
    }

    @PostMapping("/guardar-reporte")
    public String guardarReporteEnHistorial(
            @RequestParam("imagenGrafica") String imagenBase64,
            @RequestParam(value = "eventoId", required = false) Long eventoId,
            @RequestParam(value = "tipoReporte", required = false) String tipoReporte,
            @RequestParam(value = "resumenTexto", required = false) String resumenTexto,
            RedirectAttributes attributes) {
        
        Reporte r = new Reporte();
        r.setTipoReporte(tipoReporte != null ? tipoReporte.toUpperCase() : "GENERAL");
        
        String filtro = tipoReporte + ((eventoId != null && eventoId > 0) ? " | Evento ID: " + eventoId : " | Global");
        r.setParametrosFiltro(filtro);
        
        r.setFechaGeneracion(LocalDateTime.now());
        r.setDatosResumen(resumenTexto != null ? resumenTexto : "Sin resumen");
        r.setImagenBase64(imagenBase64);
        r.setEstatus(1);
        
        reporteService.guardarReporte(r);
        attributes.addFlashAttribute("msg", "✅ Reporte guardado en el historial correctamente.");
        
        return "redirect:/reporte/listareporte";
    }

    // 👇 NUEVO ENDPOINT: Generar PDF dinámico al vuelo (Soluciona el error del botón) 👇
    @PostMapping("/generar-pdf-con-grafica")
    public void generarPdfConGrafica(
            @RequestParam("imagenGrafica") String imagenBase64,
            @RequestParam(value = "eventoId", required = false) Long eventoId,
            @RequestParam(value = "tipoReporte", required = false) String tipoReporte,
            HttpServletResponse response) throws IOException {
        
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=Reporte_Preview.pdf");

        Reporte r = new Reporte();
        r.setId(0L); // ID temporal para la vista previa
        r.setTipoReporte(tipoReporte != null ? tipoReporte.toUpperCase() : "GENERAL");
        
        // Calcular el resumen automáticamente para el PDF
        Map<String, Long> datos = "categorias".equals(tipoReporte) 
                                  ? reporteService.obtenerDatosGraficaCategorias() 
                                  : reporteService.obtenerDatosGrafica(eventoId);
        
        StringBuilder resumen = new StringBuilder("Desglose de datos:\n\n");
        long total = 0;
        for (Map.Entry<String, Long> entry : datos.entrySet()) {
            resumen.append("- ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
            total += entry.getValue();
        }
        resumen.append("\nTOTAL: ").append(total);

        r.setDatosResumen(resumen.toString());
        r.setImagenBase64(imagenBase64);
        r.setFechaGeneracion(LocalDateTime.now());

        generarPdfDesdeObjeto(r, response.getOutputStream());
    }
    // 👆 FIN NUEVO ENDPOINT 👆

    @GetMapping("/ver-pdf/{id}")
    public void verPdf(@PathVariable("id") Long id, HttpServletResponse response) throws IOException {
        Reporte r = reporteService.buscarReportePorId(id);
        if (r == null) { response.sendRedirect("/reporte/listareporte"); return; }
        
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=Reporte_" + r.getId() + ".pdf");
        generarPdfDesdeObjeto(r, response.getOutputStream());
    }

    @GetMapping("/descargar-pdf/{id}")
    public void descargarPdf(@PathVariable("id") Long id, HttpServletResponse response) throws IOException {
        Reporte r = reporteService.buscarReportePorId(id);
        if (r == null) { response.sendRedirect("/reporte/listareporte"); return; }
        
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=Reporte_" + r.getId() + ".pdf");
        generarPdfDesdeObjeto(r, response.getOutputStream());
    }

    private void generarPdfDesdeObjeto(Reporte r, java.io.OutputStream outputStream) {
        try {
            Document document = new Document();
            PdfWriter.getInstance(document, outputStream);
            document.open();

            // 👇 INSERTAR LOGOS EN EL REPORTE 👇
            try {
                ClassPathResource imgFile = new ClassPathResource("static/imagenes/logos_itch.png");
                Image logo = Image.getInstance(imgFile.getInputStream().readAllBytes());
                logo.scaleToFit(400, 80);
                logo.setAlignment(Element.ALIGN_CENTER);
                document.add(logo);
                document.add(new Paragraph(" "));
            } catch (Exception e) {
                System.out.println("No se pudo cargar la imagen del logo: " + e.getMessage());
            }
            // 👆 FIN LOGOS 👆

            Font tituloFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph titulo = new Paragraph("Reporte Oficial - EventoITCH", tituloFont);
            titulo.setAlignment(Element.ALIGN_CENTER);
            document.add(titulo);
            
            document.add(new Paragraph(" "));
            Font textoFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
            
            // Manejo para vista previa (ID 0) o reporte guardado
            if (r.getId() != null && r.getId() > 0) {
                document.add(new Paragraph("ID Reporte: " + r.getId() + " | Tipo: " + r.getTipoReporte(), textoFont));
            } else {
                document.add(new Paragraph("Tipo de Reporte: " + r.getTipoReporte() + " (Vista Previa)", textoFont));
            }
            document.add(new Paragraph("Fecha de Generación: " + r.getFechaGeneracion(), textoFont));
            document.add(new Paragraph(" "));
            
            if (r.getImagenBase64() != null && !r.getImagenBase64().isEmpty()) {
                String base64Limpio = r.getImagenBase64().split(",")[1];
                byte[] imagenBytes = Base64.getDecoder().decode(base64Limpio);
                Image grafica = Image.getInstance(imagenBytes);
                grafica.scaleToFit(450, 250);
                grafica.setAlignment(Element.ALIGN_CENTER);
                document.add(grafica);
            }
            
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Resumen / Desglose:", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
            document.add(new Paragraph(r.getDatosResumen(), textoFont));
            
            document.close();
        } catch (Exception e) {
            System.out.println("Error al generar PDF: " + e.getMessage());
        }
    }

    @PostMapping("/generar-filtrado")
    public String generarFiltrado(
            @RequestParam("fechaInicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam("fechaFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            @RequestParam(value = "eventoId", required = false) Long eventoId,
            RedirectAttributes attributes) {
        Reporte r = reporteService.generarReporteFiltrado(fechaInicio, fechaFin, eventoId);
        if (r != null) attributes.addFlashAttribute("msg", "Reporte generado.");
        return "redirect:/reporte/listareporte";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarReporte(@PathVariable("id") Long id, RedirectAttributes attributes) {
        reporteService.eliminarReporte(id);
        attributes.addFlashAttribute("msg", "Reporte eliminado del historial.");
        return "redirect:/reporte/listareporte";
    }
}