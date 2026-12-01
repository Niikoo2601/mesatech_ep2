package cl.duoc.mesatech.catalogo.model;

import jakarta.persistence.*;
import java.time.Instant;

/** Resultado del flujo mesatech.catalogo.prioridad-renombrada. */
@Entity
@Table(name = "revisiones_prioridad")
public class RevisionPrioridad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, unique = true, length = 64)
    private String eventId;

    @Column(name = "prioridad_id", nullable = false)
    private Long prioridadId;

    @Column(name = "nombre_anterior", nullable = false, length = 100)
    private String nombreAnterior;

    @Column(name = "nombre_nuevo", nullable = false, length = 100)
    private String nombreNuevo;

    @Column(nullable = false, length = 30)
    private String resultado;

    @Column(name = "fecha_procesado", nullable = false)
    private Instant fechaProcesado;

    public RevisionPrioridad() {
    }

    public RevisionPrioridad(String eventId, Long prioridadId, String nombreAnterior,
                             String nombreNuevo, String resultado) {
        this.eventId = eventId;
        this.prioridadId = prioridadId;
        this.nombreAnterior = nombreAnterior;
        this.nombreNuevo = nombreNuevo;
        this.resultado = resultado;
        this.fechaProcesado = Instant.now();
    }

    public Long getId() { return id; }
    public String getEventId() { return eventId; }
    public Long getPrioridadId() { return prioridadId; }
    public String getNombreAnterior() { return nombreAnterior; }
    public String getNombreNuevo() { return nombreNuevo; }
    public String getResultado() { return resultado; }
    public Instant getFechaProcesado() { return fechaProcesado; }
}