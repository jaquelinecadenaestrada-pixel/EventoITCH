package evento.itch.service.jpa;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import evento.itch.model.Agenda;
import evento.itch.model.Asistencia;
import evento.itch.model.CodigoQR;
import evento.itch.model.Inscripcion;
import evento.itch.repository.CodigoQRRepository;
import evento.itch.service.IAgendaService;
import evento.itch.service.IAsistenciaService;
import evento.itch.service.ICodigoQRService;
import evento.itch.service.IInscripcionService;

@Service
@Primary
public class CodigoQRServiceJpa implements ICodigoQRService {

    @Autowired private CodigoQRRepository repoQR;
    @Autowired private IInscripcionService inscripcionService;
    @Autowired private IAsistenciaService asistenciaService;
    @Autowired private IAgendaService agendaService;

    // 👇 NUEVO: Lee la URL desde application.properties o variables de entorno
    @Value("${APP_URL:http://localhost:8080}")
    private String baseUrl;

    @Override
    public CodigoQR generarQR(Long inscripcionId) {
        Inscripcion inscripcion = inscripcionService.buscarInscripcionPorId(inscripcionId);
        if (inscripcion == null || !"INSCRITO".equals(inscripcion.getEstado()) || inscripcion.getEstatus() == 0) {
            return null;
        }

        Optional<CodigoQR> existente = repoQR.findByInscripcionIdAndEstatus(inscripcionId, 1);
        if (existente.isPresent()) {
            if (existente.get().getFechaExpiracion().isBefore(LocalDateTime.now())) {
                CodigoQR viejo = existente.get();
                viejo.setEstatus(0);
                repoQR.save(viejo);
            } else {
                return existente.get();
            }
        }

        try {
            String hash = UUID.randomUUID().toString();
            
            // 👇 CORREGIDO: Usa la variable baseUrl en lugar de la IP local
            String urlValidacion = baseUrl + "/qr/autoprocesar?hash=" + hash;
            
            QRCodeWriter qrWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrWriter.encode(urlValidacion, BarcodeFormat.QR_CODE, 250, 250);
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
            String base64Image = Base64.getEncoder().encodeToString(outputStream.toByteArray());

            CodigoQR qr = new CodigoQR();
            qr.setInscripcion(inscripcion);
            qr.setCodigoHash(hash);
            qr.setQrImagenBase64Url("data:image/png;base64," + base64Image);
            qr.setFechaGeneracion(LocalDateTime.now());
            qr.setFechaExpiracion(LocalDateTime.now().plusDays(2));
            qr.setFueUsado(false);
            repoQR.save(qr);
            return qr;
        } catch (Exception e) {
            System.out.println("Error al generar QR: " + e.getMessage());
            return null;
        }
    }

    @Override
    public String validarYUsarQR(String codigoHash) {
        Optional<CodigoQR> opt = repoQR.findByCodigoHashAndEstatus(codigoHash, 1);
        
        if (opt.isEmpty()) {
            return "❌ Código QR no encontrado o inválido.";
        }

        CodigoQR qr = opt.get();
        Inscripcion inscripcion = qr.getInscripcion();

        if (inscripcion == null || !"INSCRITO".equals(inscripcion.getEstado()) || inscripcion.getEstatus() == 0) {
            return "❌ La inscripción está cancelada o inactiva.";
        }

        if (Boolean.TRUE.equals(qr.getFueUsado())) {
            return "❌ Este código QR ya fue utilizado anteriormente.";
        }

        if (qr.getFechaExpiracion() != null && qr.getFechaExpiracion().isBefore(LocalDateTime.now())) {
            return "❌ El código QR ha expirado.";
        }

        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime horaInicioEvento = null;
        LocalDateTime horaFinEvento = null;

        for (Agenda a : agendaService.buscarTodasAgendas()) {
            if (a.getEvento() != null && a.getEvento().getId().equals(inscripcion.getEvento().getId())
                    && a.getFecha().equals(ahora.toLocalDate()) && a.getEstatus() == 1) {
                horaInicioEvento = LocalDateTime.of(a.getFecha(), a.getHoraInicio());
                horaFinEvento = LocalDateTime.of(a.getFecha(), a.getHoraFin());
                break;
            }
        }

        if (horaInicioEvento == null) {
            return "❌ No hay un evento programado para el día de hoy.";
        }

        LocalDateTime tiempoLimitePermitido = horaInicioEvento.minusMinutes(30);
        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern("HH:mm");

        if (ahora.isBefore(tiempoLimitePermitido)) {
            return "⏳ Aún no puedes registrar tu asistencia.\n\nDebes esperar y escanear tu código el día " 
                    + tiempoLimitePermitido.format(formatoFecha) 
                    + " a partir de las " + tiempoLimitePermitido.format(formatoHora) 
                    + " (30 minutos antes de que inicie el evento).";
        }

        if (ahora.isAfter(horaFinEvento)) {
            return "⏰ El evento ya finalizó a las " + horaFinEvento.format(formatoHora) + ". No se puede registrar asistencia.";
        }

        Asistencia asistencia = asistenciaService.registrarAsistenciaQR(inscripcion.getId());
        
        if (asistencia != null) {
            qr.setFueUsado(true);
            repoQR.save(qr);
            return "OK";
        } else {
            return "❌ Error del sistema al intentar guardar la asistencia.";
        }
    }
}