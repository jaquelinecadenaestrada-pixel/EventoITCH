package evento.itch.service.jpa;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

import evento.itch.model.Constancia;
import evento.itch.model.Evento;
import evento.itch.model.Usuario;
import evento.itch.repository.ConstanciaRepository;
import evento.itch.service.IConstanciaService;
import evento.itch.service.IEventoService;
import evento.itch.service.IUsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@Primary
public class ConstanciaServiceJpa implements IConstanciaService {

    @Autowired private ConstanciaRepository repoConstancia;
    @Autowired private IEventoService eventoService;
    @Autowired private IUsuarioService usuarioService;

    @Value("${upload.path}")
    private String uploadPath;

    @Override
    public List<Constancia> buscarTodasConstancias() {
        return repoConstancia.findByEstatus(1);
    }

    @Override
    public Constancia buscarConstanciaPorId(Long id) {
        return repoConstancia.findById(id).orElse(null);
    }

    @Override
    public Constancia generarConstancia(Long eventoId, Long estudianteId) {
        Evento evento = eventoService.buscarEventoPorId(eventoId);
        Usuario estudiante = usuarioService.buscarUsuarioPorId(estudianteId);

        if (evento == null || estudiante == null) return null;

        // Evitar duplicados
        List<Constancia> existentes = repoConstancia.findByEstudianteIdAndEstatus(estudianteId, 1);
        for (Constancia c : existentes) {
            if (c.getEvento() != null && c.getEvento().getId().equals(eventoId)) {
                return c; 
            }
        }

        String folio = "FOLIO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String nombreArchivo = "constancia_" + folio + ".pdf";

        File carpeta = new File(uploadPath);
        if (!carpeta.exists()) carpeta.mkdirs();

        File archivo = new File(carpeta, nombreArchivo);

        try (FileOutputStream fos = new FileOutputStream(archivo)) {
            Document document = new Document();
            PdfWriter.getInstance(document, fos);
            document.open();

            // 👇 INSERTAR LOGOS EN LA CONSTANCIA 👇
            try {
                ClassPathResource imgFile = new ClassPathResource("static/imagenes/logos_itch.png");
                Image logo = Image.getInstance(imgFile.getInputStream().readAllBytes());
                logo.scaleToFit(450, 90); // Tamaño proporcional
                logo.setAlignment(Element.ALIGN_CENTER);
                document.add(logo);
                document.add(new Paragraph(" ")); // Espacio inferior
            } catch (Exception e) {
                System.out.println("No se pudo cargar la imagen del logo en la constancia: " + e.getMessage());
            }
            // 👆 FIN LOGOS 👆

            Font tituloFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22);
            Font subtituloFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Font textoFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

            Paragraph titulo = new Paragraph("CONSTANCIA DE ASISTENCIA", tituloFont);
            titulo.setAlignment(Element.ALIGN_CENTER);
            document.add(titulo);

            Paragraph subtitulo = new Paragraph("EventoITCH", subtituloFont);
            subtitulo.setAlignment(Element.ALIGN_CENTER);
            document.add(subtitulo);
            
            document.add(new Paragraph(" "));
            document.add(new Paragraph("--------------------------------------------------------------------------------", textoFont));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Se otorga la presente constancia a:", textoFont));
            document.add(new Paragraph(" "));
            
            Paragraph nombreAlumno = new Paragraph(estudiante.getNombre() + " " + estudiante.getApellidos(), subtituloFont);
            nombreAlumno.setAlignment(Element.ALIGN_CENTER);
            document.add(nombreAlumno);
            
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Por su participación en el evento:", textoFont));
            
            Paragraph nombreEvento = new Paragraph(evento.getTitulo(), subtituloFont);
            nombreEvento.setAlignment(Element.ALIGN_CENTER);
            document.add(nombreEvento);
            
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Folio: " + folio, textoFont));
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            document.add(new Paragraph("Fecha de emisión: " + LocalDateTime.now().format(formatter), textoFont));
            
            document.add(new Paragraph(" "));
            document.add(new Paragraph("--------------------------------------------------------------------------------", textoFont));
            document.add(new Paragraph("Este documento es una constancia oficial generada por el sistema.", textoFont));

            document.close();
        } catch (Exception e) {
            System.out.println("ERROR AL GENERAR PDF: " + e.getMessage());
            return null;
        }

        Constancia c = new Constancia();
        c.setEvento(evento);
        c.setEstudiante(estudiante);
        c.setFolioUnico(folio);
        c.setFechaEmision(LocalDateTime.now());
        c.setUrlDocumentoPDF("/archivos/" + nombreArchivo); 
        c.setPlantillaUsada("ESTANDAR");
        repoConstancia.save(c);
        
        return c;
    }

    @Override
    public void eliminarConstancia(Long id) {
        Constancia c = buscarConstanciaPorId(id);
        if (c != null) { c.setEstatus(0); repoConstancia.save(c); }
    }
}