package cl.duoc.mesatech.solicitudes.service;

import cl.duoc.mesatech.solicitudes.dto.CrearSolicitudPeticion;
import cl.duoc.mesatech.solicitudes.model.CategoriaRecibida;
import cl.duoc.mesatech.solicitudes.model.Solicitud;
import cl.duoc.mesatech.solicitudes.repository.SolicitudRepositorio;
import cl.duoc.mesatech.solicitudes.model.EstadoSolicitud;
import org.springframework.stereotype.Service;
import cl.duoc.mesatech.solicitudes.eventos.EstadoCambiadoEvento;
import cl.duoc.mesatech.solicitudes.eventos.PublicadorEventos;
import cl.duoc.mesatech.solicitudes.eventos.SolicitudCreadaEvento;

import java.util.List;
import java.util.Optional;

@Service
public class SolicitudServicio {

    private final SolicitudRepositorio solicitudRepositorio;
    private final CategoriaRecibidaServicio categoriaRecibidaServicio;
    private final PublicadorEventos publicadorEventos;

    public SolicitudServicio(
            SolicitudRepositorio solicitudRepositorio,
            CategoriaRecibidaServicio categoriaRecibidaServicio,
            PublicadorEventos publicadorEventos) {
        this.solicitudRepositorio = solicitudRepositorio;
        this.categoriaRecibidaServicio = categoriaRecibidaServicio;
        this.publicadorEventos = publicadorEventos;
    }

    public Solicitud crearSolicitud(
            CrearSolicitudPeticion peticion,
            String usuario) {


        CategoriaRecibida categoria = categoriaRecibidaServicio
                .buscar(peticion.getCategoriaId())
                .orElseThrow(() -> new CategoriaNoDisponibleException(peticion.getCategoriaId()));

        Solicitud solicitud = new Solicitud();

        solicitud.setTitulo(peticion.getTitulo().trim());
        solicitud.setDescripcion(peticion.getDescripcion().trim());
        solicitud.setCategoriaId(categoria.getCategoriaId());
        solicitud.setCategoriaNombre(categoria.getNombre());
        solicitud.setPrioridad(
                peticion.getPrioridad().trim());
        solicitud.setUsuario(usuario.trim());

        Solicitud guardada = solicitudRepositorio.save(solicitud);
        publicadorEventos.publicarSolicitudCreada(SolicitudCreadaEvento.desde(guardada));
        return guardada;
    }

    public List<Solicitud> listarSolicitudesDelUsuario(String usuario) {
        return solicitudRepositorio
                .findByUsuarioOrderByFechaCreacionDesc(usuario.trim());
    }

    public Optional<Solicitud> buscarSolicitud(
            Long id,
            String usuario) {

        return solicitudRepositorio
                .findByIdAndUsuario(id, usuario.trim());
    }

    public List<Solicitud> listarTodasLasSolicitudes() {
        return solicitudRepositorio
                .findAllByOrderByFechaCreacionDesc();
    }

    public Optional<Solicitud> actualizarEstado(
            Long id,
            EstadoSolicitud nuevoEstado) {

        return solicitudRepositorio.findById(id).map(solicitud -> {
            EstadoSolicitud estadoAnterior = solicitud.getEstado();
            validarTransicion(estadoAnterior, nuevoEstado);

            solicitud.setEstado(nuevoEstado);
            Solicitud guardada = solicitudRepositorio.save(solicitud);

            publicadorEventos.publicarEstadoCambiado(EstadoCambiadoEvento.de(
                    guardada.getId(), estadoAnterior.name(), nuevoEstado.name()));
            return guardada;
        });
    }

    private void validarTransicion(
            EstadoSolicitud estadoActual,
            EstadoSolicitud nuevoEstado) {

        boolean transicionValida = switch (estadoActual) {
            case CREADA ->
                nuevoEstado == EstadoSolicitud.ASIGNADA
                        || nuevoEstado == EstadoSolicitud.CANCELADA;

            case ASIGNADA ->
                nuevoEstado == EstadoSolicitud.EN_PROCESO
                        || nuevoEstado == EstadoSolicitud.CANCELADA;

            case EN_PROCESO ->
                nuevoEstado == EstadoSolicitud.RESUELTA
                        || nuevoEstado == EstadoSolicitud.CANCELADA;

            case RESUELTA ->
                nuevoEstado == EstadoSolicitud.CERRADA;

            case CERRADA, CANCELADA -> false;
        };

        if (!transicionValida) {
            throw new IllegalStateException(
                    "No se puede cambiar el estado de "
                            + estadoActual
                            + " a "
                            + nuevoEstado
                            + ".");
        }
    }
}