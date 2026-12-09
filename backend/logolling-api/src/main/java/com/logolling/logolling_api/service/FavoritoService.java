package com.logolling.logolling_api.service;

import com.logolling.logolling_api.dto.PublicacionDto;
import com.logolling.logolling_api.entity.FavoritoId;
import com.logolling.logolling_api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.logolling.logolling_api.entity.EstadoPublicacion.ACTIVA;

/** El futuro controlador debe obtener idUsuario exclusivamente de la identidad autenticada. */
@Service
@Transactional(readOnly = true)
public class FavoritoService {
    private final FavoritoRepository favoritos;
    private final PublicacionRepository publicaciones;

    public FavoritoService(FavoritoRepository favoritos, PublicacionRepository publicaciones) {
        this.favoritos = favoritos;
        this.publicaciones = publicaciones;
    }

    public List<PublicacionDto> listar(long idUsuario, int pagina, int limite) {
        ValidacionCatalogo.id(idUsuario, "El usuario");
        return favoritos.listar(idUsuario, ACTIVA, ValidacionCatalogo.pagina(pagina, limite))
                .stream().map(PublicacionDto::desde).toList();
    }

    public boolean contiene(long idUsuario, long idPublicacion) {
        validar(idUsuario, idPublicacion);
        return favoritos.existsById(new FavoritoId(idUsuario, idPublicacion));
    }

    @Transactional
    public void agregar(long idUsuario, long idPublicacion) {
        validar(idUsuario, idPublicacion);
        publicaciones.bloquearActiva(idPublicacion, ACTIVA).orElseThrow(CatalogoService::publicacionInexistente);
        favoritos.agregar(idUsuario, idPublicacion);
    }

    @Transactional
    public void quitar(long idUsuario, long idPublicacion) {
        validar(idUsuario, idPublicacion);
        favoritos.quitar(idUsuario, idPublicacion);
    }

    private void validar(long idUsuario, long idPublicacion) {
        ValidacionCatalogo.id(idUsuario, "El usuario");
        ValidacionCatalogo.id(idPublicacion, "La publicación");
    }
}
