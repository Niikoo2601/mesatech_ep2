package cl.duoc.mesatech.solicitudes.repository;

import cl.duoc.mesatech.solicitudes.model.AtencionSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AtencionSolicitudRepositorio extends JpaRepository<AtencionSolicitud, Long> {
    boolean existsByEventId(String eventId);
}