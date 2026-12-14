package evento.itch.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "reportes")
public class Reporte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tipoReporte; 
    private String parametrosFiltro; 
    private LocalDateTime fechaGeneracion;
    
    @Column(length = 1000) 
    private String datosResumen; 
    
    // 👇 ESTE CAMPO ES VITAL PARA GUARDAR LA GRÁFICA 👇
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String imagenBase64;
    
    private Integer estatus = 1;

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTipoReporte() { return tipoReporte; }
    public void setTipoReporte(String tipoReporte) { this.tipoReporte = tipoReporte; }
    public String getParametrosFiltro() { return parametrosFiltro; }
    public void setParametrosFiltro(String parametrosFiltro) { this.parametrosFiltro = parametrosFiltro; }
    public LocalDateTime getFechaGeneracion() { return fechaGeneracion; }
    public void setFechaGeneracion(LocalDateTime fechaGeneracion) { this.fechaGeneracion = fechaGeneracion; }
    public String getDatosResumen() { return datosResumen; }
    public void setDatosResumen(String datosResumen) { this.datosResumen = datosResumen; }
    public Integer getEstatus() { return estatus; }
    public void setEstatus(Integer estatus) { this.estatus = estatus; }
    public String getImagenBase64() { return imagenBase64; }
    public void setImagenBase64(String imagenBase64) { this.imagenBase64 = imagenBase64; }
}