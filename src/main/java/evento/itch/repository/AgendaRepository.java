package evento.itch.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import evento.itch.model.Agenda;

public interface AgendaRepository extends JpaRepository<Agenda, Long> {
    List<Agenda> findByEstatus(Integer estatus);
    
    // 👇 NUEVA CONSULTA: Ignora el evento actual si se está editando
    @Query("SELECT a FROM Agenda a WHERE a.espacio.id = :espacioId " +
           "AND a.fecha = :fecha AND a.estatus = 1 " +
           "AND (a.horaInicio < :horaFin AND a.horaFin > :horaInicio) " +
           "AND (:eventoId IS NULL OR a.evento.id != :eventoId)")
    List<Agenda> findTraslapes(@Param("espacioId") Long espacioId,
                               @Param("fecha") LocalDate fecha,
                               @Param("horaInicio") LocalTime horaInicio,
                               @Param("horaFin") LocalTime horaFin,
                               @Param("eventoId") Long eventoId);
}