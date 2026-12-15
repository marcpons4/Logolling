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
public class ConversacionesService {
    private final ConversacionesRepository repo;
    private final PublicacionesRepository publicaciones;
    private final UsuariosRepository usuarios;

    public ConversacionesService(ConversacionesRepository r, PublicacionesRepository p, UsuariosRepository u) {
        repo = r;
        publicaciones = p;
        usuarios = u;
    }

    private ConversacionDTO dto(Conversaciones c) {
        return new ConversacionDTO(c.getIdConversacion(), c.getPublicacion().getIdPublicacion(),
                c.getInteresado().getIdUsuario());
    }

    public List<ConversacionDTO> listarInteresado(Long id) {
        return repo.findByInteresado_IdUsuario(id).stream().map(this::dto).toList();
    }

    public ConversacionDTO obtener(Long id) {
        return dto(repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Conversación no encontrada")));
    }

    public ConversacionDTO crear(CrearConversacionDTO d) {
        Publicaciones p = publicaciones.findById(d.idPublicacion())
                .orElseThrow(() -> new RecursoNoEncontradoException("Publicación no encontrada"));
        Usuarios u = usuarios.findById(d.idInteresado())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        if (p.getUsuario().getIdUsuario().equals(u.getIdUsuario()))
            throw new ReglaNegocioException("No puedes iniciar una conversación contigo mismo");
        if (repo.findByPublicacion_IdPublicacionAndInteresado_IdUsuario(d.idPublicacion(), d.idInteresado())
                .isPresent())
            throw new ReglaNegocioException("Ya existe una conversación para esta publicación");
        Conversaciones c = new Conversaciones();
        c.setPublicacion(p);
        c.setInteresado(u);
        return dto(repo.save(c));
    }
}
