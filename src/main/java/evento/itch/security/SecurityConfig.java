package evento.itch.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

import javax.sql.DataSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsManager userDetailsManager(DataSource dataSource) {
        JdbcUserDetailsManager users = new JdbcUserDetailsManager(dataSource);
        users.setUsersByUsernameQuery("select username, password, enabled from users where username = ?");
        users.setAuthoritiesByUsernameQuery("select username, authority from authorities where username = ?");
        return users;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/imagenes/**", "/archivos/**", "/uploads/**").permitAll()
                .requestMatchers("/", "/login", "/error/**").permitAll()
                .requestMatchers("/qr/autoprocesar").permitAll()
                .requestMatchers("/usuario/**", "/reporte/**", "/clima/**").hasAnyAuthority("ROLE_ADMINISTRADOR")
                .requestMatchers("/evento/**", "/agenda/**", "/espacio/**", "/categoria/**").hasAnyAuthority("ROLE_ADMINISTRADOR", "ROLE_ORGANIZADOR")
                .requestMatchers("/constancia/listaconstancia").hasAnyAuthority("ROLE_ADMINISTRADOR", "ROLE_ORGANIZADOR", "ROLE_ESTUDIANTE", "ROLE_INVITADO")
                .requestMatchers("/constancia/generar", "/constancia/eliminar/**").hasAnyAuthority("ROLE_ADMINISTRADOR", "ROLE_ORGANIZADOR")
                .requestMatchers("/inscripcion/**", "/qr/**", "/asistencia/**", "/notificacion/**")
                    .hasAnyAuthority("ROLE_ADMINISTRADOR", "ROLE_ORGANIZADOR", "ROLE_ESTUDIANTE", "ROLE_DOCENTE", "ROLE_INVITADO")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                .accessDeniedHandler(accessDeniedHandler())
            )
            .csrf(csrf -> csrf.disable())
            // 👇 CORRECCIÓN PARA LA NUBE: Deshabilita frameOptions para evitar bloqueos de proxy
            .headers(headers -> headers.frameOptions(frame -> frame.disable()));
            
        return http.build();
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            response.sendRedirect("/error/403");
        };
    }
}