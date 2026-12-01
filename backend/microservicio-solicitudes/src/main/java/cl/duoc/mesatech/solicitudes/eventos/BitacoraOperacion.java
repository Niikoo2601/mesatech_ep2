package cl.duoc.mesatech.solicitudes.eventos;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Bitacora estructurada: una linea JSON por evento en operacion.jsonl.
 * Solo registra metadatos (topico, particion, offset, clave, eventId, resultado).
 * Nunca registra tokens, contrasenas ni datos personales.
 */
@Component
public class BitacoraOperacion {

    private static final Logger log = LoggerFactory.getLogger(BitacoraOperacion.class);

    private final JsonMapper jsonMapper;
    private final Path archivo;
    private final String servicio;

    public BitacoraOperacion(
            JsonMapper jsonMapper,
            @Value("${mesatech.log.operacion}") String ruta,
            @Value("${spring.application.name}") String servicio) {
        this.jsonMapper = jsonMapper;
        this.archivo = Path.of(ruta);
        this.servicio = servicio;
    }

    /** Registro de un evento consumido (procesado, duplicado, rechazado o con error). */
    public void consumo(String nivel, String grupo, String topico, int particion, long offset,
                        String clave, String eventId, String resultado, String campo, String motivo) {
        Map<String, Object> linea = base(nivel);
        linea.put("grupo", grupo);
        linea.put("topico", topico);
        linea.put("particion", particion);
        linea.put("offset", offset);
        linea.put("clave", clave);
        linea.put("eventId", eventId);
        linea.put("resultado", resultado);
        if (campo != null) linea.put("campo", campo);
        if (motivo != null) linea.put("motivo", motivo);
        escribir(linea);
    }

    /** Registro de un evento publicado por este servicio. */
    public void publicacion(String nivel, String topico, Integer particion, Long offset,
                            String clave, String eventId, String resultado) {
        Map<String, Object> linea = base(nivel);
        linea.put("topico", topico);
        linea.put("particion", particion);
        linea.put("offset", offset);
        linea.put("clave", clave);
        linea.put("eventId", eventId);
        linea.put("resultado", resultado);
        escribir(linea);
    }

    private Map<String, Object> base(String nivel) {
        Map<String, Object> linea = new LinkedHashMap<>();
        linea.put("fecha", Instant.now().toString());
        linea.put("nivel", nivel);
        linea.put("servicio", servicio);
        return linea;
    }

    private synchronized void escribir(Map<String, Object> linea) {
        String json = jsonMapper.writeValueAsString(linea);
        log.info(json);
        try {
            if (archivo.getParent() != null) {
                Files.createDirectories(archivo.getParent());
            }
            Files.writeString(archivo, json + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException error) {
            log.warn("No se pudo escribir la bitacora {}: {}", archivo, error.getMessage());
        }
    }
}