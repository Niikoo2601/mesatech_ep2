package cl.duoc.mesatech.solicitudes.eventos;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Envia a mesatech.eventos.rechazados los eventos que no se pueden procesar.
 * Se conserva la misma clave del evento original. Se envia de forma sincrona:
 * el offset del evento original solo se confirma si el rechazo quedo guardado en Kafka.
 */
@Component
public class PublicadorRechazos {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;
    private final String topicoRechazados;
    private final String servicio;

    public PublicadorRechazos(
            KafkaTemplate<String, String> kafkaTemplate,
            JsonMapper jsonMapper,
            @Value("${mesatech.kafka.topico.rechazados}") String topicoRechazados,
            @Value("${spring.application.name}") String servicio) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
        this.topicoRechazados = topicoRechazados;
        this.servicio = servicio;
    }

    public void publicar(ConsumerRecord<String, String> origen, String eventId, String campo, String motivo) {
        Map<String, Object> rechazo = new LinkedHashMap<>();
        rechazo.put("fecha", Instant.now().toString());
        rechazo.put("servicio", servicio);
        rechazo.put("topicoOrigen", origen.topic());
        rechazo.put("particionOrigen", origen.partition());
        rechazo.put("offsetOrigen", origen.offset());
        rechazo.put("clave", origen.key());
        rechazo.put("eventId", eventId);
        rechazo.put("campo", campo);
        rechazo.put("motivo", motivo);

        try {
            kafkaTemplate.send(topicoRechazados, origen.key(), jsonMapper.writeValueAsString(rechazo))
                    .get(10, TimeUnit.SECONDS);
        } catch (Exception error) {
            throw new IllegalStateException("No se pudo publicar el rechazo", error);
        }
    }
}