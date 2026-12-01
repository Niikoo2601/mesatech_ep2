package cl.duoc.mesatech.solicitudes.model;

import jakarta.persistence.*;
import java.time.Instant;

/** Resultado del flujo mesatech.solicitudes.creadas. */
@Entity
@Table(name = "atencion_solicitudes")
public class AtencionSolicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, unique = true, length = 64)
    private String eventId;

    @Column(name = "solicitud_id", nullable = false)
    private Long solicitudId;

    @Column(nullable = false, length = 50)
    private String prioridad;

    @Column(nullable = false, length = 30)
    private String resultado;

    @Column(name = "fecha_procesado", nullable = false)
    private Instant fechaProcesado;

    public AtencionSolicitud() {
    }

    public AtencionSolicitud(String eventId, Long solicitudId, String prioridad, String resultado) {
        this.eventId = eventId;
        this.solicitudId = solicitudId;
        this.prioridad = prioridad;
        this.resultado = resultado;
        this.fechaProcesado = Instant.now();
    }

    public Long getId() { return id; }
    public String getEventId() { return eventId; }
    public Long getSolicitudId() { return solicitudId; }
    public String getPrioridad() { return prioridad; }
    public String getResultado() { return resultado; }
    public Instant getFechaProcesado() { return fechaProcesado; }
}