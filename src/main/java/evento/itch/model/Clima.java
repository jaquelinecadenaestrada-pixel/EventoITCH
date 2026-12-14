package evento.itch.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "clima")
public class Clima {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "evento_id")
    private Evento evento;

    private String ciudad;
    private Double latitud;
    private Double longitud;
    private Double temperatura;
    private Double probabilidadLluvia;
    private String condicionClimatica;
    private Double velocidadViento;
    private LocalDateTime fechaConsulta;
    private Boolean alertaRiesgo;
    private Integer estatus = 1;

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Evento getEvento() { return evento; }
    public void setEvento(Evento evento) { this.evento = evento; }
    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }
    public Double getLatitud() { return latitud; }
    public void setLatitud(Double latitud) { this.latitud = latitud; }
    public Double getLongitud() { return longitud; }
    public void setLongitud(Double longitud) { this.longitud = longitud; }
    public Double getTemperatura() { return temperatura; }
    public void setTemperatura(Double temperatura) { this.temperatura = temperatura; }
    public Double getProbabilidadLluvia() { return probabilidadLluvia; }
    public void setProbabilidadLluvia(Double probabilidadLluvia) { this.probabilidadLluvia = probabilidadLluvia; }
    public String getCondicionClimatica() { return condicionClimatica; }
    public void setCondicionClimatica(String condicionClimatica) { this.condicionClimatica = condicionClimatica; }
    public Double getVelocidadViento() { return velocidadViento; }
    public void setVelocidadViento(Double velocidadViento) { this.velocidadViento = velocidadViento; }
    public LocalDateTime getFechaConsulta() { return fechaConsulta; }
    public void setFechaConsulta(LocalDateTime fechaConsulta) { this.fechaConsulta = fechaConsulta; }
    public Boolean getAlertaRiesgo() { return alertaRiesgo; }
    public void setAlertaRiesgo(Boolean alertaRiesgo) { this.alertaRiesgo = alertaRiesgo; }
    public Integer getEstatus() { return estatus; }
    public void setEstatus(Integer estatus) { this.estatus = estatus; }
}