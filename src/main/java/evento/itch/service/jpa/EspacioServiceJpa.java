package evento.itch.service.jpa;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import evento.itch.model.Espacio;
import evento.itch.repository.EspacioRepository;
import evento.itch.service.IEspacioService;

@Service
@Primary
public class EspacioServiceJpa implements IEspacioService {

    @Autowired
    private EspacioRepository repoEspacio;

    @Override
    public List<Espacio> buscarTodosEspacios() { return repoEspacio.findByEstatus(1); }

    @Override
    public List<Espacio> buscarTodosLosEspacios() { return repoEspacio.findAll(); }

    @Override
    public Espacio buscarEspacioPorId(Long id) { return repoEspacio.findById(id).orElse(null); }

    @Override
    public void guardarEspacio(Espacio espacio) {
        // Si es edición
        if (espacio.getId() != null) {
            repoEspacio.save(espacio);
            return;
        }

        // Si es nuevo, verificamos si ya existe por nombre
        Optional<Espacio> existente = repoEspacio.findByNombreIgnoreCase(espacio.getNombre());
        
        if (existente.isPresent()) {
            Espacio esp = existente.get();
            // REGLA: Reactivar
            esp.setEstatus(1); 
            esp.setTipo(espacio.getTipo());
            esp.setCapacidad(espacio.getCapacidad());
            esp.setEsALAIreLibre(espacio.getEsALAIreLibre());
            esp.setUbicacionFisica(espacio.getUbicacionFisica());
            esp.setEstado(espacio.getEstado());
            repoEspacio.save(esp);
            System.out.println("Espacio reactivado: " + esp.getNombre());
        } else {
            repoEspacio.save(espacio);
        }
    }

    @Override
    public void eliminarEspacio(Long id) {
        Espacio esp = buscarEspacioPorId(id);
        if (esp != null) { 
            esp.setEstatus(0); 
            repoEspacio.save(esp); 
        }
    }

    @Override
    public void reactivarEspacio(Long id) {
        Espacio esp = buscarEspacioPorId(id);
        if (esp != null) { 
            esp.setEstatus(1); 
            repoEspacio.save(esp); 
        }
    }
}