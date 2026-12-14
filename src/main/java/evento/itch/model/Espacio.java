package evento.itch.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "espacios")
public class Espacio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;
    private String fotoLugar;
    private String tipo; // AULA, AUDITORIO, CANCHA, LABORATORIO
    private Integer capacidad;
    private Boolean esALAIreLibre;
    private String ubicacionFisica;
    private String estado; // DISPONIBLE, MANTENIMIENTO
    private Integer estatus = 1;

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getFotoLugar() { return fotoLugar; }
    public void setFotoLugar(String fotoLugar) { this.fotoLugar = fotoLugar; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public Integer getCapacidad() { return capacidad; }
    public void setCapacidad(Integer capacidad) { this.capacidad = capacidad; }
    public Boolean getEsALAIreLibre() { return esALAIreLibre; }
    public void setEsALAIreLibre(Boolean esALAIreLibre) { this.esALAIreLibre = esALAIreLibre; }
    public String getUbicacionFisica() { return ubicacionFisica; }
    public void setUbicacionFisica(String ubicacionFisica) { this.ubicacionFisica = ubicacionFisica; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Integer getEstatus() { return estatus; }
    public void setEstatus(Integer estatus) { this.estatus = estatus; }
}