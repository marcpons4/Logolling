package com.logolling.logolling_api.service;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.*;
import com.logolling.logolling_api.exception.*;
import com.logolling.logolling_api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@Transactional
public class PublicacionesService {
    private final PublicacionesRepository repo;
    private final UsuariosRepository usuarios;
    private final TiposServicioRepository tipos;

    public PublicacionesService(PublicacionesRepository r, UsuariosRepository u, TiposServicioRepository t) {
        repo = r;
        usuarios = u;
        tipos = t;
    }

    private PublicacionDTO dto(Publicaciones p) {
        return new PublicacionDTO(p.getIdPublicacion(), p.getUsuario().getIdUsuario(),
                p.getTipoServicio().getIdTipoServicio(), p.getTitulo(), p.getDescripcion(), p.getImagen(),
                p.getModalidad(), p.getUbicacion(), p.getEstado());
    }

    public List<PublicacionDTO> listar() {
        return repo.findAll().stream().map(this::dto).toList();
    }

    public List<PublicacionDTO> listarPorUsuario(Long id) {
        return repo.findByUsuario_IdUsuario(id).stream().map(this::dto).toList();
    }

    @Transactional(readOnly = true)
    public PublicacionDTO obtener(Long id) {
        return dto(repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Publicación no encontrada")));
    }

    public PublicacionDTO crear(CrearPublicacionDTO d) {
        Usuarios u = usuarios.findById(d.idUsuario())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        TiposServicio t = tipos.findById(d.idTipoServicio())
                .orElseThrow(() -> new RecursoNoEncontradoException("Tipo de servicio no encontrado"));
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

    public PublicacionDTO actualizar(Long id, CrearPublicacionDTO d) {
        Publicaciones p = repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Publicación no encontrada"));
        if (!p.getUsuario().getIdUsuario().equals(d.idUsuario()))
            throw new ReglaNegocioException("No se puede cambiar el propietario de una publicación");
        p.setTipoServicio(tipos.findById(d.idTipoServicio())
                .orElseThrow(() -> new RecursoNoEncontradoException("Tipo no encontrado")));
        p.setTitulo(d.titulo());
        p.setDescripcion(d.descripcion());
        p.setImagen(d.imagen());
        p.setModalidad(d.modalidad());
        p.setUbicacion(d.ubicacion());
        return dto(repo.save(p));
    }

    public void eliminar(Long id) {
        if (!repo.existsById(id))
            throw new RecursoNoEncontradoException("Publicación no encontrada");
        repo.deleteById(id);
    }
}
