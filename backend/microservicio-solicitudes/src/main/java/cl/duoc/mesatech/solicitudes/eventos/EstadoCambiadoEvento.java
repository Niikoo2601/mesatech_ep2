package cl.duoc.mesatech.solicitudes.eventos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

/**
 * Evento publicado en mesatech.solicitudes.estado-cambiado (clave = solicitudId).
 */
public class EstadoCambiadoEvento {

    private static final String ESTADOS = "CREADA|ASIGNADA|EN_PROCESO|RESUELTA|CERRADA|CANCELADA";

    @NotBlank(message = "eventId es obligatorio")
    @Size(max = 64, message = "eventId no puede superar 64 caracteres")
    private String eventId;

    @NotNull(message = "solicitudId es obligatorio")
    @Positive(message = "solicitudId debe ser positivo")
    private Long solicitudId;

    @NotBlank(message = "estadoAnterior es obligatorio")
    @Pattern(regexp = ESTADOS, message = "estadoAnterior no es un estado valido")
    private String estadoAnterior;

    @NotBlank(message = "estadoNuevo es obligatorio")
    @Pattern(regexp = ESTADOS, message = "estadoNuevo no es un estado valido")
    private String estadoNuevo;

    @NotBlank(message = "fechaEvento es obligatoria")
    private String fechaEvento;

    public EstadoCambiadoEvento() {
    }

    public static EstadoCambiadoEvento de(Long solicitudId, String estadoAnterior, String estadoNuevo) {
        EstadoCambiadoEvento evento = new EstadoCambiadoEvento();
        evento.eventId = UUID.randomUUID().toString();
        evento.solicitudId = solicitudId;
        evento.estadoAnterior = estadoAnterior;
        evento.estadoNuevo = estadoNuevo;
        evento.fechaEvento = Instant.now().toString();
        return evento;
    }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public Long getSolicitudId() { return solicitudId; }
    public void setSolicitudId(Long solicitudId) { this.solicitudId = solicitudId; }

    public String getEstadoAnterior() { return estadoAnterior; }
    public void setEstadoAnterior(String estadoAnterior) { this.estadoAnterior = estadoAnterior; }

    public String getEstadoNuevo() { return estadoNuevo; }
    public void setEstadoNuevo(String estadoNuevo) { this.estadoNuevo = estadoNuevo; }

    public String getFechaEvento() { return fechaEvento; }
    public void setFechaEvento(String fechaEvento) { this.fechaEvento = fechaEvento; }
}