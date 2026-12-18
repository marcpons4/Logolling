package com.logolling.logolling_api.service;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.*;
import com.logolling.logolling_api.exception.*;
import com.logolling.logolling_api.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ConversacionesService {
    private final ConversacionesRepository repo;
    private final PublicacionesRepository publicaciones;
    private final UsuariosRepository usuarios;

    public ConversacionesService(ConversacionesRepository repo, PublicacionesRepository publicaciones,
            UsuariosRepository usuarios) {
        this.repo = repo;
        this.publicaciones = publicaciones;
        this.usuarios = usuarios;
    }

    /** Incluye tanto las consultas propias como las recibidas por las publicaciones del usuario. */
    public List<ConversacionDTO> bandeja(Long usuario) {
        return repo.bandeja(usuario, false, null).stream().map(ConversacionDTO::conRutaFoto).toList();
    }

    public List<ConversacionDTO> listarInteresado(Long id, Long usuario) {
        comprobarInteresado(id, usuario);
        return repo.bandeja(usuario, true, null).stream().map(ConversacionDTO::conRutaFoto).toList();
    }

    public ConversacionDTO obtener(Long id, Long usuario) {
        var resultado = repo.bandeja(usuario, false, id);
        if (!resultado.isEmpty()) return resultado.getFirst().conRutaFoto();
        if (repo.existsById(id)) throw new AccessDeniedException("No participas en esta conversación");
        throw new RecursoNoEncontradoException("Conversación no encontrada");
    }

    /** Lectura, envío y descarga comparten esta misma comprobación. */
    Conversaciones autorizada(Long id, Long usuario) {
        Conversaciones chat = repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Conversación no encontrada"));
        participante(chat, usuario);
        return chat;
    }

    // Los dos únicos IDs válidos proceden de las relaciones de la conversación en MySQL.
    Usuarios participante(Conversaciones chat, Long usuario) {
        if (usuario.equals(chat.getInteresado().getIdUsuario())) return chat.getInteresado();
        Usuarios autor = chat.getPublicacion().getUsuario();
        if (usuario.equals(autor.getIdUsuario())) return autor;
        throw new AccessDeniedException("No participas en esta conversación");
    }

    private void comprobarInteresado(Long id, Long usuario) {
        if (!usuario.equals(id)) throw new AccessDeniedException("El interesado no coincide con la sesión");
    }

    @Transactional
    public ConversacionDTO crear(CrearConversacionDTO datos, Long usuario) {
        comprobarInteresado(datos.idInteresado(), usuario);
        Publicaciones publicacion = publicaciones.bloquear(datos.idPublicacion())
                .orElseThrow(() -> new RecursoNoEncontradoException("Publicación no encontrada"));
        if (publicacion.getUsuario().getIdUsuario().equals(usuario))
            throw new ReglaNegocioException("No puedes iniciar una conversación contigo mismo");
        var existente = repo.findByPublicacion_IdPublicacionAndInteresado_IdUsuario(datos.idPublicacion(), usuario);
        if (existente.isPresent()) return obtener(existente.get().getIdConversacion(), usuario);
        if (publicacion.getEstado() != Publicaciones.Estado.ACTIVA) throw new ReglaNegocioException("Publicación inactiva");
        Conversaciones chat = new Conversaciones();
        chat.setPublicacion(publicacion);
        chat.setInteresado(usuarios.getReferenceById(usuario));
        return obtener(repo.save(chat).getIdConversacion(), usuario);
    }
}
