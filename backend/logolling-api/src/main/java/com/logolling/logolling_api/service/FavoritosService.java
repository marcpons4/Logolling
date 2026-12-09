package com.logolling.logolling_api.service;

import com.logolling.logolling_api.dto.FavoritoDTO;
import com.logolling.logolling_api.entity.*;
import com.logolling.logolling_api.exception.*;
import com.logolling.logolling_api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@Transactional
public class FavoritosService {
    private final FavoritosRepository repo;
    private final UsuariosRepository usuarios;
    private final PublicacionesRepository publicaciones;

    public FavoritosService(FavoritosRepository r, UsuariosRepository u, PublicacionesRepository p) {
        repo = r;
        usuarios = u;
        publicaciones = p;
    }

    private FavoritoDTO dto(Favoritos f) {
        return new FavoritoDTO(f.getUsuario().getIdUsuario(), f.getPublicacion().getIdPublicacion());
    }

    public List<FavoritoDTO> listarUsuario(Long id) {
        return repo.findByUsuario_IdUsuario(id).stream().map(this::dto).toList();
    }

    public FavoritoDTO crear(Long uid, Long pid) {
        Usuarios u = usuarios.findById(uid)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        Publicaciones p = publicaciones.findById(pid)
                .orElseThrow(() -> new RecursoNoEncontradoException("Publicación no encontrada"));
        FavoritoId id = new FavoritoId(uid, pid);
        if (repo.existsById(id))
            throw new ReglaNegocioException("La publicación ya está en favoritos");
        Favoritos f = new Favoritos();
        f.setId(id);
        f.setUsuario(u);
        f.setPublicacion(p);
        return dto(repo.save(f));
    }

    public void eliminar(Long uid, Long pid) {
        FavoritoId id = new FavoritoId(uid, pid);
        if (!repo.existsById(id))
            throw new RecursoNoEncontradoException("Favorito no encontrado");
        repo.deleteById(id);
    }
}
