package evento.itch.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import evento.itch.model.CodigoQR;
import evento.itch.service.ICodigoQRService;

@Controller
@RequestMapping("/qr")
public class CodigoQRController {

    @Autowired 
    private ICodigoQRService qrService;

    @GetMapping("/generar/{inscripcionId}")
    public String generarQR(@PathVariable("inscripcionId") Long inscripcionId, Model model, RedirectAttributes attributes) {
        CodigoQR qr = qrService.generarQR(inscripcionId);
        if (qr == null) {
            attributes.addFlashAttribute("error", "No se pudo generar el QR (la inscripción debe estar activa y vigente).");
            return "redirect:/inscripcion/listainscripcion";
        }
        model.addAttribute("codigoQR", qr);
        return "qr/mostrarQR";
    }

    @GetMapping("/validar")
    public String mostrarValidarQR() {
        return "qr/validarQR";
    }

    @PostMapping("/procesar")
    public String procesarQR(@RequestParam("codigoHash") String codigoHash, RedirectAttributes attributes) {
        String resultado = qrService.validarYUsarQR(codigoHash);
        
        if ("OK".equals(resultado)) {
            attributes.addFlashAttribute("msg", "✅ QR válido. Asistencia registrada correctamente.");
        } else {
            attributes.addFlashAttribute("error", resultado);
        }
        return "redirect:/qr/validar";
    }

    // 👇 VISTA EXCLUSIVA PARA EL CELULAR (CON LÓGICA CLASIFICADA) 👇
    @GetMapping("/autoprocesar")
    public String autoprocesarQR(@RequestParam("hash") String hash, Model model) {
        String resultado = qrService.validarYUsarQR(hash);
        
        if ("OK".equals(resultado)) {
            model.addAttribute("estado", "EXITO");
            model.addAttribute("mensaje", "Tu entrada al evento ha sido confirmada correctamente. ¡Disfruta el evento!");
        } else if (resultado != null && resultado.contains("Aún no puedes")) {
            model.addAttribute("estado", "ESPERA");
            model.addAttribute("mensaje", resultado);
        } else {
            model.addAttribute("estado", "ERROR");
            model.addAttribute("mensaje", resultado != null ? resultado : "Ocurrió un error desconocido.");
        }
        
        return "qr/resultadoQR";
    }
}