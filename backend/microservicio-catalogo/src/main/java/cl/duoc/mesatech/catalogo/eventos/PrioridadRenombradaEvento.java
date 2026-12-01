package cl.duoc.mesatech.catalogo.eventos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

/**
 * Evento publicado en mesatech.catalogo.prioridad-renombrada (clave = prioridadId).
 */
public class PrioridadRenombradaEvento {

    @NotBlank(message = "eventId es obligatorio")
    @Size(max = 64, message = "eventId no puede superar 64 caracteres")
    private String eventId;

    @NotNull(message = "prioridadId es obligatorio")
    @Positive(message = "prioridadId debe ser positivo")
    private Long prioridadId;

    @NotBlank(message = "nombreAnterior es obligatorio")
    @Size(max = 100, message = "nombreAnterior no puede superar 100 caracteres")
    private String nombreAnterior;

    @NotBlank(message = "nombreNuevo es obligatorio")
    @Size(max = 100, message = "nombreNuevo no puede superar 100 caracteres")
    private String nombreNuevo;

    @NotBlank(message = "fechaEvento es obligatoria")
    private String fechaEvento;

    public PrioridadRenombradaEvento() {
    }

    public static PrioridadRenombradaEvento de(Long prioridadId, String nombreAnterior, String nombreNuevo) {
        PrioridadRenombradaEvento evento = new PrioridadRenombradaEvento();
        evento.eventId = UUID.randomUUID().toString();
        evento.prioridadId = prioridadId;
        evento.nombreAnterior = nombreAnterior;
        evento.nombreNuevo = nombreNuevo;
        evento.fechaEvento = Instant.now().toString();
        return evento;
    }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public Long getPrioridadId() { return prioridadId; }
    public void setPrioridadId(Long prioridadId) { this.prioridadId = prioridadId; }

    public String getNombreAnterior() { return nombreAnterior; }
    public void setNombreAnterior(String nombreAnterior) { this.nombreAnterior = nombreAnterior; }

    public String getNombreNuevo() { return nombreNuevo; }
    public void setNombreNuevo(String nombreNuevo) { this.nombreNuevo = nombreNuevo; }

    public String getFechaEvento() { return fechaEvento; }
    public void setFechaEvento(String fechaEvento) { this.fechaEvento = fechaEvento; }
}