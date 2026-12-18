package com.logolling.logolling_api.service;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.*;
import com.logolling.logolling_api.exception.*;
import com.logolling.logolling_api.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.nio.charset.StandardCharsets;

@Service
@Transactional
public class PublicacionesService {

    private final PublicacionesRepository repo;
    private final UsuariosRepository usuarios;
    private final TiposServicioRepository tipos;
    private final ServiciosRepository acuerdos;
    private final ImagenesCatalogo imagenes;

    public PublicacionesService(
            PublicacionesRepository r,
            UsuariosRepository u,
            TiposServicioRepository t, ServiciosRepository acuerdos, ImagenesCatalogo imagenes) {
        this.acuerdos = acuerdos;
        this.imagenes = imagenes;
        repo = r;
        usuarios = u;
        tipos = t;
    }

    private PublicacionDTO dto(Publicaciones p) {
        return new PublicacionDTO(
                p.getIdPublicacion(),
                p.getUsuario().getIdUsuario(),
                p.getTiposServicio().stream().map(TiposServicio::getIdTipoServicio).sorted().toList(),
                p.getTitulo(),
                p.getDescripcion(),
                ReferenciaImagen.publicacion(p.getIdPublicacion(), p.getImagen()),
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

    public PublicacionDTO crear(CrearPublicacionDTO d, Long idUsuario, MultipartFile imagen, UUID intento) {
        boolean reintentable = imagen != null && intento != null;
        Usuarios u = (reintentable ? usuarios.bloquear(idUsuario) : usuarios.findById(idUsuario))
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Usuario no encontrado"));

        UUID idImagen = null;
        if (reintentable) {
            // El mismo intento de una cuenta conserva su UUID si se pierde la primera respuesta.
            idImagen = UUID.nameUUIDFromBytes((idUsuario + ":" + intento).getBytes(StandardCharsets.UTF_8));
            var anterior = repo.findFirstByImagenIn(List.of(idImagen + ".jpg", idImagen + ".png"));
            if (anterior.isPresent()) {
                var existente = anterior.get();
                if (existente.getUsuario().getIdUsuario().equals(idUsuario)) return dto(existente);
                throw new ReglaNegocioException("No se pudo repetir el alta con esa referencia");
            }
        }

        Publicaciones p = new Publicaciones();
        p.setUsuario(u);
        cambiarCategorias(p, d);
        p.setImagen(idImagen == null ? imagenes.publicaciones.cambiar(null, imagen, false)
                : imagenes.publicaciones.guardarAlta(imagen, idImagen));
        p.setTitulo(d.titulo());
        p.setDescripcion(d.descripcion());
        p.setModalidad(d.modalidad());
        p.setUbicacion(d.ubicacion());

        return dto(repo.save(p));
    }

    public PublicacionDTO actualizar(
            Long id,
            CrearPublicacionDTO d,
            Long idUsuario,
            boolean esAdmin,
            MultipartFile imagen,
            boolean quitarImagen) {

        Publicaciones p = repo.bloquear(id)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException("Publicación no encontrada"));

        comprobarPropietario(p, idUsuario, esAdmin);
        if (p.getEstado() == Publicaciones.Estado.ELIMINADA) throw CatalogoService.publicacionInexistente();

        cambiarCategorias(p, d);
        p.setImagen(imagenes.publicaciones.cambiar(p.getImagen(), imagen, quitarImagen));

        p.setTitulo(d.titulo());
        p.setDescripcion(d.descripcion());
        p.setModalidad(d.modalidad());
        p.setUbicacion(d.ubicacion());

        return dto(repo.save(p));
    }

    @Transactional(readOnly = true)
    public Resource imagen(Long id, Long visitante, String nombre) {
        var p = repo.findById(id).orElseThrow(CatalogoService::publicacionInexistente);
        boolean propia = p.getUsuario().getIdUsuario().equals(visitante);
        if (!nombre.equals(p.getImagen()) || p.getEstado() != Publicaciones.Estado.ACTIVA
                && (!propia || p.getEstado() == Publicaciones.Estado.ELIMINADA)) {
            throw CatalogoService.publicacionInexistente();
        }
        return imagenes.publicaciones.abrir(nombre);
    }

    private void cambiarCategorias(Publicaciones publicacion, CrearPublicacionDTO datos) {
        var ids = new HashSet<>(datos.categorias());
        var categorias = tipos.findAllById(ids);
        if (categorias.size() != ids.size()) {
            throw new RecursoNoEncontradoException("Tipo de servicio no encontrado");
        }
        // Cambiamos los enlaces dentro de la misma transacción que guarda la publicación.
        publicacion.getTiposServicio().clear();
        publicacion.getTiposServicio().addAll(categorias);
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