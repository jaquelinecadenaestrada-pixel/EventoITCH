package evento.itch.service;

import java.util.List;
import evento.itch.model.Usuario;

public interface IUsuarioService {
    List<Usuario> buscarTodosUsuarios();
    List<Usuario> buscarTodosLosUsuarios();
    Usuario buscarUsuarioPorId(Long id);
    void guardarUsuario(Usuario usuario);
    void eliminarUsuario(Long id);
    void reactivarUsuario(Long id);
    
    // 👇 NUEVO MÉTODO AGREGADO
    Usuario buscarPorUsername(String username); 
}