package cl.duoc.mesatech.catalogo.eventos;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Publica los eventos de Catalogo en Kafka. La clave es prioridadId,
 * asi todos los renombres de una misma prioridad caen en la misma particion.
 */
@Component
public class PublicadorEventos {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;
    private final BitacoraOperacion bitacora;
    private final String topicoRenombrada;

    public PublicadorEventos(
            KafkaTemplate<String, String> kafkaTemplate,
            JsonMapper jsonMapper,
            BitacoraOperacion bitacora,
            @Value("${mesatech.kafka.topico.renombrada}") String topicoRenombrada) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
        this.bitacora = bitacora;
        this.topicoRenombrada = topicoRenombrada;
    }

    public void publicarPrioridadRenombrada(PrioridadRenombradaEvento evento) {
        String clave = String.valueOf(evento.getPrioridadId());
        String json = jsonMapper.writeValueAsString(evento);
        kafkaTemplate.send(topicoRenombrada, clave, json).whenComplete((resultado, error) -> {
            if (error != null) {
                bitacora.publicacion("ERROR", topicoRenombrada, null, null, clave,
                        evento.getEventId(), "PUBLICACION_FALLIDA");
            } else {
                var meta = resultado.getRecordMetadata();
                bitacora.publicacion("INFO", topicoRenombrada, meta.partition(), meta.offset(), clave,
                        evento.getEventId(), "PUBLICADO");
            }
        });
    }
}