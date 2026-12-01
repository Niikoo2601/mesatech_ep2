package cl.duoc.mesatech.solicitudes.service;

import cl.duoc.mesatech.solicitudes.eventos.EstadoCambiadoEvento;
import cl.duoc.mesatech.solicitudes.eventos.SolicitudCreadaEvento;
import cl.duoc.mesatech.solicitudes.model.AtencionSolicitud;
import cl.duoc.mesatech.solicitudes.model.HistorialEstado;
import cl.duoc.mesatech.solicitudes.repository.AtencionSolicitudRepositorio;
import cl.duoc.mesatech.solicitudes.repository.HistorialEstadoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas de negocio de los eventos consumidos. Devuelve el resultado aplicado,
 * o DUPLICADO si el eventId ya se habia procesado (idempotencia).
 */
@Service
public class ProcesadorEventosServicio {

    public static final String DUPLICADO = "DUPLICADO";

    private final AtencionSolicitudRepositorio atencionRepositorio;
    private final HistorialEstadoRepositorio historialRepositorio;

    public ProcesadorEventosServicio(
            AtencionSolicitudRepositorio atencionRepositorio,
            HistorialEstadoRepositorio historialRepositorio) {
        this.atencionRepositorio = atencionRepositorio;
        this.historialRepositorio = historialRepositorio;
    }

    /** Prioridad ALTA -> ATENCION_PREFERENTE; cualquier otra -> ATENCION_NORMAL. */
    @Transactional
    public String procesarSolicitudCreada(SolicitudCreadaEvento evento) {
        if (atencionRepositorio.existsByEventId(evento.getEventId())) {
            return DUPLICADO;
        }
        String prioridad = evento.getPrioridad().trim();
        String resultado = "ALTA".equalsIgnoreCase(prioridad)
                ? "ATENCION_PREFERENTE"
                : "ATENCION_NORMAL";

        atencionRepositorio.save(new AtencionSolicitud(
                evento.getEventId(), evento.getSolicitudId(), prioridad, resultado));
        return resultado;
    }

    /** Nuevo estado RESUELTA o CERRADA -> SALIO_DE_ATENCION; cualquier otro -> EN_SEGUIMIENTO. */
    @Transactional
    public String procesarEstadoCambiado(EstadoCambiadoEvento evento) {
        if (historialRepositorio.existsByEventId(evento.getEventId())) {
            return DUPLICADO;
        }
        String nuevo = evento.getEstadoNuevo();
        String resultado = ("RESUELTA".equals(nuevo) || "CERRADA".equals(nuevo))
                ? "SALIO_DE_ATENCION"
                : "EN_SEGUIMIENTO";

        historialRepositorio.save(new HistorialEstado(
                evento.getEventId(), evento.getSolicitudId(),
                evento.getEstadoAnterior(), nuevo, resultado));
        return resultado;
    }
}