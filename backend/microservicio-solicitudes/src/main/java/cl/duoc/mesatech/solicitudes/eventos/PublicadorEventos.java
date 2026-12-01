package cl.duoc.mesatech.solicitudes.eventos;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Publica los eventos de Solicitudes en Kafka. La clave es siempre solicitudId,
 * asi todos los eventos de una misma solicitud caen en la misma particion (orden garantizado).
 */
@Component
public class PublicadorEventos {

    private static final Logger log = LoggerFactory.getLogger(PublicadorEventos.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;
    private final String topicoCreadas;
    private final String topicoEstado;

    public PublicadorEventos(
            KafkaTemplate<String, String> kafkaTemplate,
            JsonMapper jsonMapper,
            @Value("${mesatech.kafka.topico.creadas}") String topicoCreadas,
            @Value("${mesatech.kafka.topico.estado}") String topicoEstado) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
        this.topicoCreadas = topicoCreadas;
        this.topicoEstado = topicoEstado;
    }

    public void publicarSolicitudCreada(SolicitudCreadaEvento evento) {
        publicar(topicoCreadas, String.valueOf(evento.getSolicitudId()), evento.getEventId(), evento);
    }

    public void publicarEstadoCambiado(EstadoCambiadoEvento evento) {
        publicar(topicoEstado, String.valueOf(evento.getSolicitudId()), evento.getEventId(), evento);
    }

    private void publicar(String topico, String clave, String eventId, Object evento) {
        String json = jsonMapper.writeValueAsString(evento);
        kafkaTemplate.send(topico, clave, json).whenComplete((resultado, error) -> {
            if (error != null) {
                log.error("Publicacion fallida topico={} clave={} eventId={} motivo={}",
                        topico, clave, eventId, error.getClass().getSimpleName());
            } else {
                var meta = resultado.getRecordMetadata();
                log.info("Evento publicado topico={} particion={} offset={} clave={} eventId={}",
                        topico, meta.partition(), meta.offset(), clave, eventId);
            }
        });
    }
}