package com.logolling.logolling_api.service;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.Publicacion;
import com.logolling.logolling_api.exception.ErrorApi;
import com.logolling.logolling_api.repository.*;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.logolling.logolling_api.entity.EstadoPublicacion.ACTIVA;

@Service
@Transactional(readOnly = true)
public class CatalogoService {
    private final TipoServicioRepository tipos;
    private final PublicacionRepository publicaciones;

    public CatalogoService(TipoServicioRepository tipos, PublicacionRepository publicaciones) {
        this.tipos = tipos;
        this.publicaciones = publicaciones;
    }

    public List<TipoServicioDto> categorias() {
        return tipos.findAll(Sort.by("nombre", "id")).stream().map(TipoServicioDto::desde).toList();
    }

    public PaginaDto<PublicacionDto> buscar(String texto, Integer categoria, int pagina, int limite) {
        if (categoria != null) {
            ValidacionCatalogo.id(categoria, "La categoría");
        }
        var solicitud = ValidacionCatalogo.pagina(pagina, limite);
        var resultado = publicaciones.buscar(ACTIVA, categoria, patronDeBusqueda(texto), solicitud);
        return new PaginaDto<>(resultado.map(PublicacionDto::desde).getContent(), pagina, resultado.hasNext());
    }

    public PublicacionDto publicacion(long id) {
        return PublicacionDto.desde(buscarActiva(id));
    }

    Publicacion buscarActiva(long id) {
        ValidacionCatalogo.id(id, "La publicación");
        return publicaciones.findByIdAndEstado(id, ACTIVA).orElseThrow(CatalogoService::publicacionInexistente);
    }

    static ErrorApi publicacionInexistente() {
        return new ErrorApi(HttpStatus.NOT_FOUND, "Publicación inexistente");
    }

    private String patronDeBusqueda(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String limpio = texto.strip();
        if (limpio.length() > 200) {
            throw new ErrorApi(HttpStatus.BAD_REQUEST, "El texto debe tener como máximo 200 caracteres");
        }
        // El parámetro enlazado evita interpolación SQL. El escape conserva %, _ y ! como texto literal.
        return "%" + limpio.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }
}
