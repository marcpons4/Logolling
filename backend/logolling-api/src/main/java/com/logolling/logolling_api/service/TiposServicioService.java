package com.logolling.logolling_api.service;

import com.logolling.logolling_api.dto.TipoServicioDTO;
import com.logolling.logolling_api.entity.TiposServicio;
import com.logolling.logolling_api.exception.*;
import com.logolling.logolling_api.repository.TiposServicioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@Transactional
public class TiposServicioService {
    private final TiposServicioRepository repo;

    public TiposServicioService(TiposServicioRepository repo) {
        this.repo = repo;
    }

    private TipoServicioDTO dto(TiposServicio t) {
        return new TipoServicioDTO(t.getIdTipoServicio(), t.getNombre(), t.getIcono());
    }

    public List<TipoServicioDTO> listar() {
        return repo.findAll().stream().map(this::dto).toList();
    }

    @Transactional(readOnly = true)
    public TipoServicioDTO obtener(Integer id) {
        return dto(repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Tipo de servicio no encontrado")));
    }

    public TipoServicioDTO crear(String nombre, String icono) {
        if (repo.existsByNombre(nombre))
            throw new ReglaNegocioException("Ya existe ese tipo de servicio");
        return dto(repo.save(new TiposServicio(nombre, icono)));
    }

    public TipoServicioDTO actualizar(Integer id, String nombre, String icono) {
        TiposServicio t = repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Tipo no encontrado"));
        t.setNombre(nombre);
        t.setIcono(icono);
        return dto(repo.save(t));
    }

    public void eliminar(Integer id) {
        if (!repo.existsById(id))
            throw new RecursoNoEncontradoException("Tipo no encontrado");
        repo.deleteById(id);
    }
}
