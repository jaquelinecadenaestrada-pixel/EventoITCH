package evento.itch.service;

import evento.itch.model.CodigoQR;

public interface ICodigoQRService {
    CodigoQR generarQR(Long inscripcionId);
    
    // Retorna "OK" si el registro es exitoso o un String con el mensaje de error.
    String validarYUsarQR(String codigoHash);
}