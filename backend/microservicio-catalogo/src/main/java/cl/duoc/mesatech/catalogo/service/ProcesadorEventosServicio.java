package cl.duoc.mesatech.catalogo.service;

import cl.duoc.mesatech.catalogo.eventos.PrioridadRenombradaEvento;
import cl.duoc.mesatech.catalogo.model.RevisionPrioridad;
import cl.duoc.mesatech.catalogo.repository.RevisionPrioridadRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/**
 * Regla de negocio del evento prioridad-renombrada. Devuelve el resultado aplicado,
 * o DUPLICADO si el eventId ya se habia procesado (idempotencia).
 */
@Service
public class ProcesadorEventosServicio {

    public static final String DUPLICADO = "DUPLICADO";

    private final RevisionPrioridadRepositorio revisionRepositorio;

    public ProcesadorEventosServicio(RevisionPrioridadRepositorio revisionRepositorio) {
        this.revisionRepositorio = revisionRepositorio;
    }

    /**
     * Si los nombres son iguales tras normalizar (espacios y mayusculas) -> CORRECCION_FORMATO;
     * si cambia el texto real -> REVISION_REQUERIDA.
     */
    @Transactional
    public String procesarPrioridadRenombrada(PrioridadRenombradaEvento evento) {
        if (revisionRepositorio.existsByEventId(evento.getEventId())) {
            return DUPLICADO;
        }
        String resultado = normalizar(evento.getNombreAnterior()).equals(normalizar(evento.getNombreNuevo()))
                ? "CORRECCION_FORMATO"
                : "REVISION_REQUERIDA";

        revisionRepositorio.save(new RevisionPrioridad(
                evento.getEventId(), evento.getPrioridadId(),
                evento.getNombreAnterior(), evento.getNombreNuevo(), resultado));
        return resultado;
    }

    static String normalizar(String texto) {
        return texto.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}