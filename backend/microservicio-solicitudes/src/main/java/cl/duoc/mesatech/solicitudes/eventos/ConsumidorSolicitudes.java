package cl.duoc.mesatech.solicitudes.eventos;

import cl.duoc.mesatech.solicitudes.service.ProcesadorEventosServicio;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.util.Comparator;
import java.util.Set;
import java.util.function.Function;

/**
 * Consume los eventos de Solicitudes. Cada evento se convierte a su DTO, se valida
 * y luego se aplica la regla de negocio. Los eventos invalidos van a mesatech.eventos.rechazados.
 */
@Component
public class ConsumidorSolicitudes {

    private final JsonMapper jsonMapper;
    private final Validator validator;
    private final ProcesadorEventosServicio procesador;
    private final PublicadorRechazos publicadorRechazos;
    private final BitacoraOperacion bitacora;
    private final String grupo;
    private final long demoraMs;

    public ConsumidorSolicitudes(
            JsonMapper jsonMapper,
            Validator validator,
            ProcesadorEventosServicio procesador,
            PublicadorRechazos publicadorRechazos,
            BitacoraOperacion bitacora,
            @Value("${spring.kafka.consumer.group-id}") String grupo,
            @Value("${mesatech.kafka.demora-ms}") long demoraMs) {
        this.jsonMapper = jsonMapper;
        this.validator = validator;
        this.procesador = procesador;
        this.publicadorRechazos = publicadorRechazos;
        this.bitacora = bitacora;
        this.grupo = grupo;
        this.demoraMs = demoraMs;
    }

    @KafkaListener(
            id = "solicitudes-creadas",
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${mesatech.kafka.topico.creadas}",
            concurrency = "${mesatech.kafka.concurrencia}")
    public void escucharCreadas(ConsumerRecord<String, String> registro) {
        procesar(registro, SolicitudCreadaEvento.class,
                SolicitudCreadaEvento::getSolicitudId,
                SolicitudCreadaEvento::getEventId,
                procesador::procesarSolicitudCreada);
    }

    @KafkaListener(
            id = "solicitudes-estado",
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${mesatech.kafka.topico.estado}",
            concurrency = "${mesatech.kafka.concurrencia}")
    public void escucharEstado(ConsumerRecord<String, String> registro) {
        procesar(registro, EstadoCambiadoEvento.class,
                EstadoCambiadoEvento::getSolicitudId,
                EstadoCambiadoEvento::getEventId,
                procesador::procesarEstadoCambiado);
    }

    private <T> void procesar(ConsumerRecord<String, String> registro,
                              Class<T> tipo,
                              Function<T, Long> solicitudId,
                              Function<T, String> eventId,
                              Function<T, String> regla) {
        // 1. JSON -> DTO
        T evento;
        try {
            if (registro.value() == null) {
                rechazar(registro, null, "json", "mensaje vacio");
                return;
            }
            evento = jsonMapper.readValue(registro.value(), tipo);
        } catch (JacksonException error) {
            rechazar(registro, null, "json", "JSON mal formado o con tipos invalidos");
            return;
        }

        // 2. Validacion Jakarta del DTO
        Set<ConstraintViolation<T>> errores = validator.validate(evento);
        if (!errores.isEmpty()) {
            ConstraintViolation<T> primero = errores.stream()
                    .min(Comparator.comparing(v -> v.getPropertyPath().toString()))
                    .get();
            rechazar(registro, eventId.apply(evento),
                    primero.getPropertyPath().toString(), primero.getMessage());
            return;
        }

        // 3. La clave del mensaje debe ser el solicitudId (garantiza orden por solicitud)
        if (!String.valueOf(solicitudId.apply(evento)).equals(registro.key())) {
            rechazar(registro, eventId.apply(evento), "clave", "la clave no coincide con solicitudId");
            return;
        }

        // 4. Demora configurable (solo para la prueba de lag)
        esperar();

        // 5. Regla de negocio + guardado en RDS (idempotente por eventId)
        String resultado;
        try {
            resultado = regla.apply(evento);
        } catch (DataIntegrityViolationException duplicado) {
            resultado = ProcesadorEventosServicio.DUPLICADO;
        }

        bitacora.consumo("INFO", grupo, registro.topic(), registro.partition(), registro.offset(),
                registro.key(), eventId.apply(evento), resultado, null, null);
    }

    private void rechazar(ConsumerRecord<String, String> registro, String eventId, String campo, String motivo) {
        publicadorRechazos.publicar(registro, eventId, campo, motivo);
        bitacora.consumo("WARN", grupo, registro.topic(), registro.partition(), registro.offset(),
                registro.key(), eventId, "RECHAZADO", campo, motivo);
    }

    private void esperar() {
        if (demoraMs <= 0) {
            return;
        }
        try {
            Thread.sleep(demoraMs);
        } catch (InterruptedException interrupcion) {
            Thread.currentThread().interrupt();
        }
    }
}