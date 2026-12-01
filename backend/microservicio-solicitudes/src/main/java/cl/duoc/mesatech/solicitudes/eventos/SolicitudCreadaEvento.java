package cl.duoc.mesatech.solicitudes.eventos;

import cl.duoc.mesatech.solicitudes.model.Solicitud;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

/**
 * Evento publicado en mesatech.solicitudes.creadas (clave = solicitudId).
 * No incluye datos personales: solo identificadores y la prioridad.
 */
public class SolicitudCreadaEvento {

    @NotBlank(message = "eventId es obligatorio")
    @Size(max = 64, message = "eventId no puede superar 64 caracteres")
    private String eventId;

    @NotNull(message = "solicitudId es obligatorio")
    @Positive(message = "solicitudId debe ser positivo")
    private Long solicitudId;

    @NotBlank(message = "prioridad es obligatoria")
    @Size(max = 50, message = "prioridad no puede superar 50 caracteres")
    private String prioridad;

    @NotNull(message = "categoriaId es obligatorio")
    @Positive(message = "categoriaId debe ser positivo")
    private Long categoriaId;

    @NotBlank(message = "fechaEvento es obligatoria")
    private String fechaEvento;

    public SolicitudCreadaEvento() {
    }

    public static SolicitudCreadaEvento desde(Solicitud solicitud) {
        SolicitudCreadaEvento evento = new SolicitudCreadaEvento();
        evento.eventId = UUID.randomUUID().toString();
        evento.solicitudId = solicitud.getId();
        evento.prioridad = solicitud.getPrioridad();
        evento.categoriaId = solicitud.getCategoriaId();
        evento.fechaEvento = Instant.now().toString();
        return evento;
    }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public Long getSolicitudId() { return solicitudId; }
    public void setSolicitudId(Long solicitudId) { this.solicitudId = solicitudId; }

    public String getPrioridad() { return prioridad; }
    public void setPrioridad(String prioridad) { this.prioridad = prioridad; }

    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }

    public String getFechaEvento() { return fechaEvento; }
    public void setFechaEvento(String fechaEvento) { this.fechaEvento = fechaEvento; }
}