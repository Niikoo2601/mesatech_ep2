package cl.duoc.mesatech.catalogo.service;

import cl.duoc.mesatech.catalogo.dto.PrioridadDTO;
import cl.duoc.mesatech.catalogo.model.Prioridad;
import cl.duoc.mesatech.catalogo.repository.PrioridadRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cl.duoc.mesatech.catalogo.eventos.PrioridadRenombradaEvento;
import cl.duoc.mesatech.catalogo.eventos.PublicadorEventos;
import java.util.Objects;

import java.util.List;

@Service
public class PrioridadServicio {

    @Autowired
    private PrioridadRepositorio prioridadRepositorio;

    @Autowired
    private PublicadorEventos publicadorEventos;

    public List<Prioridad> obtenerTodas() {
        return prioridadRepositorio.findAll();
    }

    public Prioridad obtenerPorId(Long id) {
        return prioridadRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Prioridad no encontrada"));
    }

    public Prioridad crear(PrioridadDTO dto) {
        Prioridad prioridad = new Prioridad();
        prioridad.setNombre(dto.getNombre());
        prioridad.setDescripcion(dto.getDescripcion());
        return prioridadRepositorio.save(prioridad);
    }

    public Prioridad actualizar(Long id, PrioridadDTO dto) {
        Prioridad prioridad = obtenerPorId(id);
        String nombreAnterior = prioridad.getNombre();

        prioridad.setNombre(dto.getNombre());
        prioridad.setDescripcion(dto.getDescripcion());
        Prioridad guardada = prioridadRepositorio.save(prioridad);
        if (!Objects.equals(nombreAnterior, guardada.getNombre())) {
            publicadorEventos.publicarPrioridadRenombrada(
                    PrioridadRenombradaEvento.de(guardada.getId(), nombreAnterior, guardada.getNombre()));
        }
        return guardada;
    }

    public void eliminar(Long id) {
        prioridadRepositorio.deleteById(id);
    }
}