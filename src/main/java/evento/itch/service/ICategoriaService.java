package evento.itch.service;

import java.util.List;
import evento.itch.model.Categoria;

public interface ICategoriaService {
    List<Categoria> buscarTodasCategoria();
    List<Categoria> buscarTodasLasCategorias();
    Categoria buscarCategoriaPorId(Long id);
    void guardarCategoria(Categoria categoria);
    void eliminarCategoria(Long id);
    void reactivarCategoria(Long id);
}