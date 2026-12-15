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
public class ServiciosService {
    private final ServiciosRepository repo;
    private final PublicacionesRepository publicaciones;
    private final UsuariosRepository usuarios;

    public ServiciosService(ServiciosRepository r, PublicacionesRepository p, UsuariosRepository u) {
        repo = r;
        publicaciones = p;
        usuarios = u;
    }

    private ServicioDTO dto(Servicios s) {
        return new ServicioDTO(s.getIdServicio(), s.getPublicacion().getIdPublicacion(),
                s.getSolicitante().getIdUsuario(), s.getEstado(), s.getFechaServicio());
    }

    public List<ServicioDTO> listarSolicitante(Long id) {
        return repo.findBySolicitante_IdUsuario(id).stream().map(this::dto).toList();
    }

    public List<ServicioDTO> listarPropietario(Long id) {
        return repo.findByPublicacion_Usuario_IdUsuario(id).stream().map(this::dto).toList();
    }

    public ServicioDTO obtener(Long id) {
        return dto(repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Servicio no encontrado")));
    }

    public ServicioDTO crear(CrearServicioDTO d) {
        Publicaciones p = publicaciones.findById(d.idPublicacion())
                .orElseThrow(() -> new RecursoNoEncontradoException("Publicación no encontrada"));
        Usuarios u = usuarios.findById(d.idSolicitante())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        if (p.getUsuario().getIdUsuario().equals(u.getIdUsuario()))
            throw new ReglaNegocioException("No puedes solicitar tu propia publicación");
        if (p.getEstado() != Publicaciones.Estado.ACTIVA)
            throw new ReglaNegocioException("La publicación no está activa");
        Servicios s = new Servicios();
        s.setPublicacion(p);
        s.setSolicitante(u);
        s.setFechaServicio(d.fechaServicio());
        return dto(repo.save(s));
    }

    public ServicioDTO cambiarEstado(Long id, Servicios.Estado estado) {
        Servicios s = repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Servicio no encontrado"));
        s.setEstado(estado);
        return dto(repo.save(s));
    }
}
