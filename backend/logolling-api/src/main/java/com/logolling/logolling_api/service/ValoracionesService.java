package com.logolling.logolling_api.service;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.*;
import com.logolling.logolling_api.exception.*;
import com.logolling.logolling_api.repository.*;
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

    public ValoracionDTO obtener(Long id) {
        return dto(repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Valoración no encontrada")));
    }

    public ValoracionDTO crear(CrearValoracionDTO d) {
        Servicios s = servicios.findById(d.idServicio())
                .orElseThrow(() -> new RecursoNoEncontradoException("Servicio no encontrado"));
        if (s.getEstado() != Servicios.Estado.COMPLETADO)
            throw new ReglaNegocioException("Solo se pueden valorar servicios completados");
        if (repo.existsById(d.idServicio()))
            throw new ReglaNegocioException("Este servicio ya tiene una valoración");
        Valoraciones v = new Valoraciones();
        v.setServicio(s);
        v.setPuntuacion(d.puntuacion());
        v.setComentario(d.comentario());
        return dto(repo.save(v));
    }
}
