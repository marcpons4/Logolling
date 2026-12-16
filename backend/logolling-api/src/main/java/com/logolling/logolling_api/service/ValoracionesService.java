package com.logolling.logolling_api.service;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.*;
import com.logolling.logolling_api.exception.*;
import com.logolling.logolling_api.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ValoracionesService {
    private final ValoracionesRepository repo;
    private final ServiciosRepository servicios;

    public ValoracionesService(ValoracionesRepository r, ServiciosRepository s) {
        repo = r;
        servicios = s;
    }

    private ValoracionDTO dto(Valoraciones v) {
        return new ValoracionDTO(v.getIdServicio(), v.getPuntuacion(), v.getComentario());
    }

    @Transactional(readOnly = true)
    public ValoracionDTO obtener(Long id, Long usuario) {
        Servicios s = servicios.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Servicio no encontrado"));
        ServiciosService.comprobarParticipante(s, usuario);
        return dto(repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Valoración no encontrada")));
    }

    /** Solo quien recibió el servicio puede puntuarlo una vez, después de completarse. */
    public ValoracionDTO crear(CrearValoracionDTO d, Long usuario) {
        Servicios s = servicios.buscarParaEscritura(d.idServicio())
                .orElseThrow(() -> new RecursoNoEncontradoException("Servicio no encontrado"));
        if (!s.getSolicitante().getIdUsuario().equals(usuario)
                || s.getPublicacion().getUsuario().getIdUsuario().equals(usuario))
            throw new AccessDeniedException("Solo el solicitante puede valorar este servicio");
        if (s.getEstado() != Servicios.Estado.COMPLETADO)
            throw new ReglaNegocioException("Solo se pueden valorar servicios completados");
        if (repo.existsById(d.idServicio()))
            throw new ReglaNegocioException("Este servicio ya tiene una valoración");
        Valoraciones v = new Valoraciones();
        // @MapsId toma la clave primaria del servicio. MySQL también impide duplicados.
        v.setServicio(s);
        v.setPuntuacion(d.puntuacion());
        v.setComentario(d.comentario());
        return dto(repo.saveAndFlush(v));
    }
}
