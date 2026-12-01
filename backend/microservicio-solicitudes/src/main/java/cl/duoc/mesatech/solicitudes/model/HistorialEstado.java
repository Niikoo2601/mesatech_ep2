package cl.duoc.mesatech.solicitudes.model;

import jakarta.persistence.*;
import java.time.Instant;

/** Resultado del flujo mesatech.solicitudes.estado-cambiado. */
@Entity
@Table(name = "historial_estados")
public class HistorialEstado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, unique = true, length = 64)
    private String eventId;

    @Column(name = "solicitud_id", nullable = false)
    private Long solicitudId;

    @Column(name = "estado_anterior", nullable = false, length = 20)
    private String estadoAnterior;

    @Column(name = "estado_nuevo", nullable = false, length = 20)
    private String estadoNuevo;

    @Column(nullable = false, length = 30)
    private String resultado;

    @Column(name = "fecha_procesado", nullable = false)
    private Instant fechaProcesado;

    public HistorialEstado() {
    }

    public HistorialEstado(String eventId, Long solicitudId, String estadoAnterior,
                           String estadoNuevo, String resultado) {
        this.eventId = eventId;
        this.solicitudId = solicitudId;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.resultado = resultado;
        this.fechaProcesado = Instant.now();
    }

    public Long getId() { return id; }
    public String getEventId() { return eventId; }
    public Long getSolicitudId() { return solicitudId; }
    public String getEstadoAnterior() { return estadoAnterior; }
    public String getEstadoNuevo() { return estadoNuevo; }
    public String getResultado() { return resultado; }
    public Instant getFechaProcesado() { return fechaProcesado; }
}