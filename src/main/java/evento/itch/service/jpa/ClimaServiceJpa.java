package evento.itch.service.jpa;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import evento.itch.model.Clima;
import evento.itch.model.Evento;
import evento.itch.repository.ClimaRepository;
import evento.itch.service.IClimaService;

@Service
@Primary
public class ClimaServiceJpa implements IClimaService {

    @Autowired
    private ClimaRepository repoClima;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public Clima consultarClimaYEvaluarRiesgo(Evento evento, double lat, double lon, String ciudad) {
        // Consultamos Open-Meteo (Latitud y Longitud de Chilpancingo por defecto)
        String url = String.format(
            "https://api.open-meteo.com/v1/forecast?latitude=%f&longitude=%f&current=temperature_2m,precipitation,weather_code,wind_speed_10m",
            lat, lon
        );

        try {
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response != null && response.containsKey("current")) {
                Map<String, Object> current = (Map<String, Object>) response.get("current");
                
                Double temp = ((Number) current.get("temperature_2m")).doubleValue();
                Double precipitacion = ((Number) current.get("precipitation")).doubleValue();
                Double viento = ((Number) current.get("wind_speed_10m")).doubleValue();
                Integer codigoClima = ((Number) current.get("weather_code")).intValue();

                // REGLAS DE RIESGO (WMO Weather interpretation codes)
                // Códigos > 50 indican lluvia, > 70 nieve, > 80 chubascos, > 90 tormentas
                boolean esPeligroso = false;
                String condicion = "Despejado";

                if (codigoClima >= 95) {
                    condicion = "Tormenta Eléctrica";
                    esPeligroso = true;
                } else if (codigoClima >= 80) {
                    condicion = "Chubascos Fuertes";
                    esPeligroso = true;
                } else if (codigoClima >= 61) {
                    condicion = "Lluvia Moderada/Fuerte";
                    esPeligroso = true;
                } else if (codigoClima >= 51) {
                    condicion = "Llovizna";
                } else if (codigoClima >= 1) {
                    condicion = "Parcialmente Nublado";
                }

                // Si hay viento mayor a 40 km/h, también es riesgo
                if (viento > 40) {
                    esPeligroso = true;
                    condicion += " y Vientos Fuertes";
                }

                // Calculamos un aproximado de probabilidad (para mostrar en pantalla)
                Double probLluvia = (precipitacion > 0 || codigoClima >= 51) ? 80.0 : 15.0;

                Clima clima = new Clima();
                clima.setEvento(evento);
                clima.setCiudad(ciudad);
                clima.setLatitud(lat);
                clima.setLongitud(lon);
                clima.setTemperatura(temp);
                clima.setProbabilidadLluvia(probLluvia);
                clima.setCondicionClimatica(condicion);
                clima.setVelocidadViento(viento);
                clima.setFechaConsulta(LocalDateTime.now());
                clima.setAlertaRiesgo(esPeligroso); // True si es peligroso
                clima.setEstatus(1);

                repoClima.save(clima);
                return clima;
            }
        } catch (Exception e) {
            System.out.println("Error al consultar clima: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Clima buscarUltimoClimaPorEvento(Long eventoId) {
        Optional<Clima> opt = repoClima.findTopByEventoIdAndEstatusOrderByFechaConsultaDesc(eventoId, 1);
        return opt.orElse(null);
    }

    @Override
    public List<Clima> buscarTodosLosClimas() {
        return repoClima.findAll(); 
    }
}