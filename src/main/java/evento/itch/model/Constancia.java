package evento.itch.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "constancias")
public class Constancia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "estudiante_id")
    private Usuario estudiante;

    @ManyToOne
    @JoinColumn(name = "evento_id")
    private Evento evento;

    private String folioUnico;
    private LocalDateTime fechaEmision;
    private String urlDocumentoPDF;
    private String plantillaUsada;
    private Integer estatus = 1;

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Usuario getEstudiante() { return estudiante; }
    public void setEstudiante(Usuario estudiante) { this.estudiante = estudiante; }
    public Evento getEvento() { return evento; }
    public void setEvento(Evento evento) { this.evento = evento; }
    public String getFolioUnico() { return folioUnico; }
    public void setFolioUnico(String folioUnico) { this.folioUnico = folioUnico; }
    public LocalDateTime getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDateTime fechaEmision) { this.fechaEmision = fechaEmision; }
    public String getUrlDocumentoPDF() { return urlDocumentoPDF; }
    public void setUrlDocumentoPDF(String urlDocumentoPDF) { this.urlDocumentoPDF = urlDocumentoPDF; }
    public String getPlantillaUsada() { return plantillaUsada; }
    public void setPlantillaUsada(String plantillaUsada) { this.plantillaUsada = plantillaUsada; }
    public Integer getEstatus() { return estatus; }
    public void setEstatus(Integer estatus) { this.estatus = estatus; }
}