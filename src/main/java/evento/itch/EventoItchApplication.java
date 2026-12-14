package evento.itch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class EventoItchApplication {

	public static void main(String[] args) {
		SpringApplication.run(EventoItchApplication.class, args);
        
        // 👇 Esto generará el hash real en la consola
        System.out.println("=================================================");
        System.out.println("HASH REAL DE admin123: " + new BCryptPasswordEncoder().encode("admin123"));
        System.out.println("=================================================");
	}
}
