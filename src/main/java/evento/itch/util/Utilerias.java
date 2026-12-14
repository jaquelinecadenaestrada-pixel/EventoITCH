package evento.itch.util;

import java.io.File;
import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;

public class Utilerias {

    public static String guardarArchivo(MultipartFile multiPart, String ruta) {
        if (multiPart == null || multiPart.isEmpty()) {
            return null;
        }

        String nombreOriginal = multiPart.getOriginalFilename();
        if (nombreOriginal == null || nombreOriginal.isEmpty()) {
            return null;
        }

        // Limpiar nombre y agregar prefijo aleatorio
        nombreOriginal = nombreOriginal.replace(" ", "-");
        String nombreFinal = randomAlphaNumeric(8) + "_" + nombreOriginal;

        try {
            // Asegurar que la carpeta existe
            File carpeta = new File(ruta);
            if (!carpeta.exists()) {
                carpeta.mkdirs();
                System.out.println("Carpeta creada en: " + carpeta.getAbsolutePath());
            }

            File archivoDestino = new File(carpeta, nombreFinal);
            multiPart.transferTo(archivoDestino);
            System.out.println("Archivo guardado: " + archivoDestino.getAbsolutePath());
            return nombreFinal;

        } catch (IOException e) {
            System.out.println("Error al guardar archivo: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public static String randomAlphaNumeric(int count) {
        String CARACTERES = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder builder = new StringBuilder();
        while (count-- != 0) {
            int character = (int) (Math.random() * CARACTERES.length());
            builder.append(CARACTERES.charAt(character));
        }
        return builder.toString();
    }
}