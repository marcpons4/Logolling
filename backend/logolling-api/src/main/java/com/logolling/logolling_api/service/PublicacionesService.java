package com.logolling.logolling_api.service;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.*;
import com.logolling.logolling_api.exception.*;
import com.logolling.logolling_api.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
@Transactional
public class PublicacionesService {

    private final PublicacionesRepository repo;
    private final UsuariosRepository usuarios;
    private final TiposServicioRepository tipos;
    private final ServiciosRepository acuerdos;

    public PublicacionesService(
            PublicacionesRepository r,
            UsuariosRepository u,
            TiposServicioRepository t, ServiciosRepository acuerdos) {
        this.acuerdos = acuerdos;
        repo = r;
        usuarios = u;
        tipos = t;
    }

    private PublicacionDTO dto(Publicaciones p) {
        return new PublicacionDTO(
                p.getIdPublicacion(),
                p.getUsuario().getIdUsuario(),
                p.getTipoServicio().getIdTipoServicio(),
                p.getTitulo(),
                p.getDescripcion(),
                p.getImagen(),
                p.getModalidad(),
                p.getUbicacion(),
                p.getEstado()
        );
    }

    private void comprobarPropietario(
            Publicaciones p,
            Long idUsuario,
            boolean esAdmin) {

        if (!p.getUsuario().getIdUsuario().equals(idUsuario)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No tienes permiso para modificar esta publicación"
            );
        }
    }

    public List<PublicacionDTO> listarVisibles(Long usuario, boolean admin) {
        if (admin) return listar();
        return repo.findByEstadoOrUsuario_IdUsuario(Publicaciones.Estado.ACTIVA, usuario)
                .stream().map(this::dto).toList();
    }

    public List<PublicacionDTO> listarActivasPorUsuario(Long usuario) {
        return repo.findByUsuario_IdUsuarioAndEstado(usuario, Publicaciones.Estado.ACTIVA)
                .stream().map(this::dto).toList();
    }

    public List<PublicacionDTO> listar() {
        return repo.findAll().stream().map(this::dto).toList();
    }

    public List<PublicacionDTO> listarPorUsuario(Long id) {
        return repo.findByUsuario_IdUsuario(id)
                .stream().map(this::dto).toList();
    }

    @Transactional(readOnly = true)
    public PublicacionDTO obtener(Long id) {
        return dto(repo.findById(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "Publicación no encontrada")));
    }

    public PublicacionDTO crear(CrearPublicacionDTO d, Long idUsuario) {

        Usuarios u = usuarios.findById(idUsuario)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Usuario no encontrado"));

        TiposServicio t = tipos.findById(d.idTipoServicio())
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Tipo de servicio no encontrado"));

        Publicaciones p = new Publicaciones();

        p.setUsuario(u);
        p.setTipoServicio(t);
        p.setTitulo(d.titulo());
        p.setDescripcion(d.descripcion());
        p.setImagen(d.imagen());
        p.setModalidad(d.modalidad());
        p.setUbicacion(d.ubicacion());

        return dto(repo.save(p));
    }

    public PublicacionDTO actualizar(
            Long id,
            CrearPublicacionDTO d,
            Long idUsuario,
            boolean esAdmin) {

        Publicaciones p = repo.bloquear(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Publicación no encontrada"));

        comprobarPropietario(p, idUsuario, esAdmin);

        p.setTipoServicio(tipos.findById(d.idTipoServicio())
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Tipo no encontrado")));

        p.setTitulo(d.titulo());
        p.setDescripcion(d.descripcion());
        p.setImagen(d.imagen());
        p.setModalidad(d.modalidad());
        p.setUbicacion(d.ubicacion());

        return dto(repo.save(p));
    }

    public void eliminar(Long id, Long idUsuario, boolean esAdmin) {

        Publicaciones p = repo.bloquear(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Publicación no encontrada"));

        comprobarPropietario(p, idUsuario, esAdmin);

        if (acuerdos.existsByPublicacion_IdPublicacionAndEstadoIn(id, ServiciosService.ACTIVOS))
            throw new ReglaNegocioException("Hay un acuerdo activo para esta publicación");
        p.setEstado(Publicaciones.Estado.ELIMINADA);
    }
}