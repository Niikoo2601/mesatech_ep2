package cl.duoc.mesatech.solicitudes.config;

import cl.duoc.mesatech.solicitudes.eventos.BitacoraOperacion;
import cl.duoc.mesatech.solicitudes.eventos.PublicadorRechazos;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/**
 * Errores transitorios (ej. RDS no disponible): 3 reintentos con 1 segundo de espera.
 * Si se agotan, el evento se envia a mesatech.eventos.rechazados y se confirma el offset,
 * para que la particion no quede bloqueada.
 */
@Configuration
public class KafkaConfig {

    @Bean
    DefaultErrorHandler manejadorErroresKafka(
            PublicadorRechazos publicadorRechazos,
            BitacoraOperacion bitacora,
            @Value("${spring.kafka.consumer.group-id}") String grupo) {

        DefaultErrorHandler manejador = new DefaultErrorHandler((registro, error) -> {
            @SuppressWarnings("unchecked")
            ConsumerRecord<String, String> origen = (ConsumerRecord<String, String>) registro;
            String motivo = "reintentos agotados: " + causaRaiz(error);
            publicadorRechazos.publicar(origen, null, "procesamiento", motivo);
            bitacora.consumo("ERROR", grupo, origen.topic(), origen.partition(), origen.offset(),
                    origen.key(), null, "RECHAZADO", "procesamiento", motivo);
        }, new FixedBackOff(1000L, 3L));

        manejador.setRetryListeners((registro, error, intento) ->
                bitacora.consumo("WARN", grupo, registro.topic(), registro.partition(), registro.offset(),
                        String.valueOf(registro.key()), null, "REINTENTO", null,
                        "intento " + intento + ": " + causaRaiz(error)));

        return manejador;
    }

    private static String causaRaiz(Throwable error) {
        Throwable causa = error;
        while (causa.getCause() != null && causa.getCause() != causa) {
            causa = causa.getCause();
        }
        return causa.getClass().getSimpleName();
    }
}