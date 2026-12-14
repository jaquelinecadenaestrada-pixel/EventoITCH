package evento.itch.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import evento.itch.model.CodigoQR;

public interface CodigoQRRepository extends JpaRepository<CodigoQR, Long> {
    Optional<CodigoQR> findByCodigoHashAndEstatus(String codigoHash, Integer estatus);
    Optional<CodigoQR> findByInscripcionIdAndEstatus(Long inscripcionId, Integer estatus);
}