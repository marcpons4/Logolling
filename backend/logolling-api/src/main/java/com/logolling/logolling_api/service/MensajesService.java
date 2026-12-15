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
public class MensajesService {
    private final MensajesRepository repo;
    private final ConversacionesRepository conversaciones;
    private final UsuariosRepository usuarios;

    public MensajesService(MensajesRepository r, ConversacionesRepository c, UsuariosRepository u) {
        repo = r;
        conversaciones = c;
        usuarios = u;
    }

    private MensajeDTO dto(Mensajes m) {
        return new MensajeDTO(m.getIdMensaje(), m.getConversacion().getIdConversacion(), m.getEmisor().getIdUsuario(),
                m.getContenido(), m.getFechaEnvio(), m.isLeido());
    }

    public List<MensajeDTO> listarConversacion(Long id) {
        if (!conversaciones.existsById(id))
            throw new RecursoNoEncontradoException("Conversación no encontrada");
        return repo.findByConversacion_IdConversacionOrderByFechaEnvioAsc(id).stream().map(this::dto).toList();
    }

    public MensajeDTO crear(CrearMensajeDTO d) {
        Conversaciones c = conversaciones.findById(d.idConversacion())
                .orElseThrow(() -> new RecursoNoEncontradoException("Conversación no encontrada"));
        Usuarios u = usuarios.findById(d.idEmisor())
                .orElseThrow(() -> new RecursoNoEncontradoException("Emisor no encontrado"));
        Long propietario = c.getPublicacion().getUsuario().getIdUsuario();
        Long interesado = c.getInteresado().getIdUsuario();
        if (!u.getIdUsuario().equals(propietario) && !u.getIdUsuario().equals(interesado))
            throw new ReglaNegocioException("El usuario no participa en esta conversación");
        Mensajes m = new Mensajes();
        m.setConversacion(c);
        m.setEmisor(u);
        m.setContenido(d.contenido());
        return dto(repo.save(m));
    }

    public void marcarLeido(Long id) {
        Mensajes m = repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Mensaje no encontrado"));
        m.setLeido(true);
        repo.save(m);
    }
}
