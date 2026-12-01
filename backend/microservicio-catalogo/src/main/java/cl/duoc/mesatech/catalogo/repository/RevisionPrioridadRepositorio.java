package cl.duoc.mesatech.catalogo.repository;

import cl.duoc.mesatech.catalogo.model.RevisionPrioridad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RevisionPrioridadRepositorio extends JpaRepository<RevisionPrioridad, Long> {
    boolean existsByEventId(String eventId);
}