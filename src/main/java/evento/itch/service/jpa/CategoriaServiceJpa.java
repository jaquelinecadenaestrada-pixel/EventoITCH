package evento.itch.service.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import evento.itch.model.Categoria;
import evento.itch.repository.CategoriaRepository;
import evento.itch.service.ICategoriaService;

@Service
@Primary
public class CategoriaServiceJpa implements ICategoriaService {

    @Autowired
    private CategoriaRepository repoCategoria;

    @Override
    public List<Categoria> buscarTodasCategoria() {
        return repoCategoria.findByEstatus(1);
    }

    @Override
    public List<Categoria> buscarTodasLasCategorias() {
        return repoCategoria.findAll();
    }

    @Override
    public Categoria buscarCategoriaPorId(Long id) {
        return repoCategoria.findById(id).orElse(null);
    }

    @Override
    public void guardarCategoria(Categoria categoria) {
        // 1. Buscamos si ya existe alguna con ese nombre
        List<Categoria> existentes = repoCategoria.findByNombreIgnoreCase(categoria.getNombre());

        if (!existentes.isEmpty()) {
            // Si hay duplicados, tomamos la primera (o la que esté activa)
            Categoria categoriaPrincipal = existentes.get(0);
            
            // Si hay más de una, las borramos de la base de datos para limpiar
            if (existentes.size() > 1) {
                for (int i = 1; i < existentes.size(); i++) {
                    repoCategoria.delete(existentes.get(i));
                }
            }

            // ACTUALIZAR Y REACTIVAR
            categoriaPrincipal.setEstatus(1); // Se asegura de que quede activa
            categoriaPrincipal.setDescripcion(categoria.getDescripcion());
            categoriaPrincipal.setColor(categoria.getColor());
            repoCategoria.save(categoriaPrincipal);
            
            System.out.println("Categoría actualizada/reactivada y duplicados eliminados: " + categoriaPrincipal.getNombre());
        } else {
            // Si no existe, se crea nueva
            repoCategoria.save(categoria);
            System.out.println("Categoría nueva creada: " + categoria.getNombre());
        }
    }

    @Override
    public void eliminarCategoria(Long id) {
        Categoria cat = buscarCategoriaPorId(id);
        if (cat != null) {
            cat.setEstatus(0); // Borrado lógico
            repoCategoria.save(cat);
        }
    }

    @Override
    public void reactivarCategoria(Long id) {
        Categoria cat = buscarCategoriaPorId(id);
        if (cat != null) {
            cat.setEstatus(1);
            repoCategoria.save(cat);
        }
    }
}