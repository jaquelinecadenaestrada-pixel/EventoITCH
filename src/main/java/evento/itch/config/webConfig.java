package evento.itch.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class webConfig implements WebMvcConfigurer {

    @Value("${upload.path}")
    private String uploadPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Limpiamos la ruta para evitar errores de doble diagonal
        String rutaLimpia = uploadPath.replace("\\", "/");
        if (!rutaLimpia.endsWith("/")) {
            rutaLimpia += "/";
        }

        // Mapeo para que el navegador encuentre los PDFs y fotos
        registry.addResourceHandler("/archivos/**")
                .addResourceLocations("file:" + rutaLimpia);
                
        registry.addResourceHandler("/imagenes/**")
                .addResourceLocations("file:" + rutaLimpia);
    }
}