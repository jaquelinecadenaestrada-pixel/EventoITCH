package evento.itch.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import evento.itch.model.Reporte;

public interface ReporteRepository extends JpaRepository<Reporte, Long> {
    
    List<Reporte> findByEstatusOrderByFechaGeneracionDesc(Integer estatus);
    List<Reporte> findByTipoReporteAndEstatus(String tipoReporte, Integer estatus);

    @Query("SELECT COUNT(i) FROM Inscripcion i WHERE i.fechaInscripcion BETWEEN :inicio AND :fin AND i.estatus = 1")
    Long countInscripcionesPorRango(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("SELECT COUNT(a) FROM Asistencia a WHERE a.fechaHoraEntrada BETWEEN :inicio AND :fin AND a.estatus = 1")
    Long countAsistenciasPorRango(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("SELECT COUNT(i) FROM Inscripcion i WHERE i.evento.id = :eventoId AND i.estatus = 1 AND i.estado = 'INSCRITO'")
    Long countInscritosPorEvento(@Param("eventoId") Long eventoId);

    @Query("SELECT COUNT(a) FROM Asistencia a WHERE a.evento.id = :eventoId AND a.estatus = 1")
    Long countAsistenciasPorEvento(@Param("eventoId") Long eventoId);

    @Query("SELECT COUNT(i) FROM Inscripcion i WHERE i.estatus = 1 AND i.estado = 'INSCRITO'")
    Long countInscritosGlobal();

    @Query("SELECT COUNT(a) FROM Asistencia a WHERE a.estatus = 1")
    Long countAsistenciasGlobal();
}