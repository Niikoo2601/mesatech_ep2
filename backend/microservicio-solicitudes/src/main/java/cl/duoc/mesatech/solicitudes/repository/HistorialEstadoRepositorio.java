package cl.duoc.mesatech.solicitudes.repository;

import cl.duoc.mesatech.solicitudes.model.HistorialEstado;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistorialEstadoRepositorio extends JpaRepository<HistorialEstado, Long> {
    boolean existsByEventId(String eventId);
}