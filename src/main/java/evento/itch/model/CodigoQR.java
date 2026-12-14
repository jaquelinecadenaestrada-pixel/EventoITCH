package evento.itch.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "codigo_qr")
public class CodigoQR {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "inscripcion_id")
    private Inscripcion inscripcion;

    private String codigoHash;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String qrImagenBase64Url;

    private LocalDateTime fechaGeneracion;
    private LocalDateTime fechaExpiracion;
    private Boolean fueUsado;
    private Integer estatus = 1;

    // 👇 NUEVO CAMPO PARA GUARDAR EL MENSAJE DE ERROR O ÉXITO 👇
    @Transient
    private String mensajeValidacion;

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Inscripcion getInscripcion() { return inscripcion; }
    public void setInscripcion(Inscripcion inscripcion) { this.inscripcion = inscripcion; }
    public String getCodigoHash() { return codigoHash; }
    public void setCodigoHash(String codigoHash) { this.codigoHash = codigoHash; }
    public String getQrImagenBase64Url() { return qrImagenBase64Url; }
    public void setQrImagenBase64Url(String qrImagenBase64Url) { this.qrImagenBase64Url = qrImagenBase64Url; }
    public LocalDateTime getFechaGeneracion() { return fechaGeneracion; }
    public void setFechaGeneracion(LocalDateTime fechaGeneracion) { this.fechaGeneracion = fechaGeneracion; }
    public LocalDateTime getFechaExpiracion() { return fechaExpiracion; }
    public void setFechaExpiracion(LocalDateTime fechaExpiracion) { this.fechaExpiracion = fechaExpiracion; }
    public Boolean getFueUsado() { return fueUsado; }
    public void setFueUsado(Boolean fueUsado) { this.fueUsado = fueUsado; }
    public Integer getEstatus() { return estatus; }
    public void setEstatus(Integer estatus) { this.estatus = estatus; }
    public String getMensajeValidacion() { return mensajeValidacion; }
    public void setMensajeValidacion(String mensajeValidacion) { this.mensajeValidacion = mensajeValidacion; }
}