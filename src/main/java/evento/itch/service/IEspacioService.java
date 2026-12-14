package evento.itch.service;

import java.util.List;
import evento.itch.model.Espacio;

public interface IEspacioService {
    List<Espacio> buscarTodosEspacios(); // Solo activos (para combos)
    List<Espacio> buscarTodosLosEspacios(); // Todos (para la tabla)
    Espacio buscarEspacioPorId(Long id);
    void guardarEspacio(Espacio espacio);
    void eliminarEspacio(Long id);
    void reactivarEspacio(Long id);
}