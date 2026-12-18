package com.logolling.logolling_api.service;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.Publicaciones;
import com.logolling.logolling_api.exception.ErrorApi;
import com.logolling.logolling_api.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


import static com.logolling.logolling_api.entity.Publicaciones.Estado.ACTIVA;

@Service
@Transactional(readOnly = true)
public class CatalogoService {
    private final PublicacionesRepository publicaciones;

    public CatalogoService(PublicacionesRepository publicaciones) {
        this.publicaciones = publicaciones;
    }

    public PaginaDto<FichaCatalogo> buscar(String texto, List<Integer> categorias, Long usuario,
                                          long semilla, int pagina, int limite) {
        categorias.forEach(id -> ValidacionCatalogo.id(id == null ? 0 : id, "La categoría"));
        if (semilla < 0 || semilla >= 2147483647L) {
            throw new ErrorApi(HttpStatus.BAD_REQUEST, "Semilla fuera del intervalo permitido");
        }
        var solicitud = ValidacionCatalogo.pagina(pagina, limite);
        // Con la misma semilla cada página usa el mismo orden y el ID deshace los empates.
        var resultado = publicaciones.buscar(ACTIVA, usuario, categorias.isEmpty(),
                categorias.isEmpty() ? List.of(0) : categorias, patronDeBusqueda(texto), semilla, solicitud);
        return new PaginaDto<>(resultado.map(FichaCatalogo::desde).getContent(), pagina, resultado.hasNext());
    }

    public FichaCatalogo publicacion(long id) {
        return FichaCatalogo.desde(buscarActiva(id));
    }

    Publicaciones buscarActiva(long id) {
        ValidacionCatalogo.id(id, "La publicación");
        return publicaciones.findByIdPublicacionAndEstado(id, ACTIVA).orElseThrow(CatalogoService::publicacionInexistente);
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
