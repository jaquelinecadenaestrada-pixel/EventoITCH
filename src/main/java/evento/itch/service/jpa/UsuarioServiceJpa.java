package evento.itch.service.jpa;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;

import evento.itch.model.Usuario;
import evento.itch.repository.UsuarioRepository;
import evento.itch.service.IUsuarioService;

@Service
@Primary
public class UsuarioServiceJpa implements IUsuarioService {

    @Autowired private UsuarioRepository repoUsuario;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private UserDetailsManager userDetailsManager;
    @Autowired private JdbcTemplate jdbcTemplate;

    @Override
    public List<Usuario> buscarTodosUsuarios() { 
        return repoUsuario.findByEstatus(1, Sort.by("id").ascending()); 
    }

    @Override
    public List<Usuario> buscarTodosLosUsuarios() { 
        return repoUsuario.findAll(Sort.by("id").ascending()); 
    }

    @Override
    public Usuario buscarUsuarioPorId(Long id) { 
        return repoUsuario.findById(id).orElse(null); 
    }

    @Override
    @Transactional
    public void guardarUsuario(Usuario usuario) {
        boolean esNuevo = (usuario.getId() == null);
        boolean cambiarPassword = (usuario.getPassword() != null && !usuario.getPassword().trim().isEmpty());

        // 1. Limpieza del username
        if (usuario.getUsername() != null) {
            String userLimpio = usuario.getUsername().toLowerCase()
                .replace("á", "a").replace("é", "e").replace("í", "i")
                .replace("ó", "o").replace("ú", "u").replace("ñ", "n")
                .replace(" ", "").replace(".", "").replace("@", "");
            usuario.setUsername(userLimpio);
        }

        String username = usuario.getUsername();
        String rol = usuario.getRol();

        if (rol != null && !rol.startsWith("ROLE_")) {
            rol = "ROLE_" + rol;
        }
        
        // El tipoUsuario se vuelve igual al rol, pero sin el "ROLE_"
        if (rol != null) {
            usuario.setTipoUsuario(rol.replace("ROLE_", ""));
        }

        // 2. Guardar en la tabla normal de usuarios
        if (esNuevo) {
            usuario.setEstatus(1);
            repoUsuario.save(usuario);
        } else {
            Usuario existente = buscarUsuarioPorId(usuario.getId());
            if (existente != null) {
                usuario.setEstatus(existente.getEstatus());
                
                // Si cambió el username, borramos el registro viejo de seguridad
                if (existente.getUsername() != null && !existente.getUsername().equals(username)) {
                    jdbcTemplate.update("DELETE FROM authorities WHERE username = ?", existente.getUsername());
                    jdbcTemplate.update("DELETE FROM users WHERE username = ?", existente.getUsername());
                }

                if (!cambiarPassword) {
                    usuario.setPassword(existente.getPassword());
                }
                repoUsuario.save(usuario);
            }
        }

        // 3. Sincronizar con Spring Security (users y authorities)
        if (userDetailsManager.userExists(username)) {
            if (cambiarPassword) {
                jdbcTemplate.update("UPDATE users SET password = ? WHERE username = ?", 
                    passwordEncoder.encode(usuario.getPassword()), username);
            }
        } else {
            jdbcTemplate.update("INSERT INTO users (username, password, enabled) VALUES (?, ?, 1)", 
                username, 
                cambiarPassword ? passwordEncoder.encode(usuario.getPassword()) : passwordEncoder.encode("123456"));
        }
        
        // 4. FORZAR ACTUALIZACIÓN DEL ROL (Para evitar que Hibernate lo ignore)
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM authorities WHERE username = ?", Integer.class, username);
            
        if (count != null && count > 0) {
            jdbcTemplate.update("UPDATE authorities SET authority = ? WHERE username = ?", rol, username);
        } else {
            jdbcTemplate.update("INSERT INTO authorities (username, authority) VALUES (?, ?)", username, rol);
        }
    }

    @Override
    @Transactional
    public void eliminarUsuario(Long id) {
        Usuario usu = buscarUsuarioPorId(id);
        if (usu != null) {
            usu.setEstatus(0);
            repoUsuario.save(usu);
            if (usu.getUsername() != null) {
                jdbcTemplate.update("UPDATE users SET enabled = 0 WHERE username = ?", usu.getUsername());
            }
        }
    }

    @Override
    @Transactional
    public void reactivarUsuario(Long id) {
        Usuario usu = buscarUsuarioPorId(id);
        if (usu != null) {
            usu.setEstatus(1);
            repoUsuario.save(usu);
            if (usu.getUsername() != null) {
                jdbcTemplate.update("UPDATE users SET enabled = 1 WHERE username = ?", usu.getUsername());
            }
        }
    }

    @Override
    public Usuario buscarPorUsername(String username) {
        // Usa findFirstByUsername para evitar el error de resultado no único
        return repoUsuario.findFirstByUsername(username).orElse(null);
    }
}