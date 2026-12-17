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
public class DisponibilidadSemanalService {
    private final DisponibilidadSemanalRepository repo;
    private final UsuariosRepository usuarios;

    public DisponibilidadSemanalService(DisponibilidadSemanalRepository r, UsuariosRepository u) {
        repo = r;
        usuarios = u;
    }

    private DisponibilidadDTO dto(DisponibilidadSemanal d) {
        return new DisponibilidadDTO(d.getUsuario().getIdUsuario(), d.getId().getDiaSemana(), d.getId().getHora(),
                d.getEstado());
    }

    public List<DisponibilidadDTO> listarUsuario(Long id) {
        return repo.findByUsuario_IdUsuario(id).stream().map(this::dto).toList();
    }

    public DisponibilidadDTO crear(CrearDisponibilidadDTO d) {
        return guardar(d, true);
    }

    public DisponibilidadDTO guardar(CrearDisponibilidadDTO d) {
        return guardar(d, false);
    }

    private DisponibilidadDTO guardar(CrearDisponibilidadDTO d, boolean soloNueva) {
        if (d.hora().getMinute() != 0 || d.hora().getSecond() != 0 || d.hora().getNano() != 0
                || d.hora().getHour() > 23)
            throw new ReglaNegocioException("La hora debe ser una franja exacta");
        Usuarios u = usuarios.findById(d.idUsuario())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        DisponibilidadSemanalId id = new DisponibilidadSemanalId(d.idUsuario(), d.diaSemana(), d.hora());
        if (soloNueva && repo.existsById(id))
            throw new ReglaNegocioException("La franja ya existe");
        DisponibilidadSemanal x = repo.findById(id).orElseGet(DisponibilidadSemanal::new);
        x.setId(id);
        x.setUsuario(u);
        x.setEstado(d.estado());
        return dto(repo.save(x));
    }

    public List<DisponibilidadDTO> guardarSemana(Long usuario, List<CrearDisponibilidadDTO> cambios) {
        for (var franja : cambios) {
            if (!usuario.equals(franja.idUsuario())) throw new org.springframework.security.access.AccessDeniedException("Otro calendario");
            guardar(franja);
        }
        return listarUsuario(usuario);
    }

    public void eliminar(Long uid, Byte dia, java.time.LocalTime hora) {
        DisponibilidadSemanalId id = new DisponibilidadSemanalId(uid, dia, hora);
        if (!repo.existsById(id))
            throw new RecursoNoEncontradoException("Franja no encontrada");
        repo.deleteById(id);
    }
}
