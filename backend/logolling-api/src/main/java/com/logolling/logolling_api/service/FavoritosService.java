package com.logolling.logolling_api.service;

import com.logolling.logolling_api.dto.FichaCatalogo;
import com.logolling.logolling_api.dto.FavoritoDTO;
import com.logolling.logolling_api.entity.FavoritoId;
import com.logolling.logolling_api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.logolling.logolling_api.entity.Publicaciones.Estado.ACTIVA;

/** El controlador contrasta el ID de la ruta con la identidad del JWT. */
@Service
@Transactional(readOnly = true)
public class FavoritosService {
    private final FavoritosRepository favoritos;
    private final PublicacionesRepository publicaciones;

    public FavoritosService(FavoritosRepository favoritos, PublicacionesRepository publicaciones) {
        this.favoritos = favoritos;
        this.publicaciones = publicaciones;
    }

    public List<FavoritoDTO> listarUsuario(Long id) {
        return favoritos.findByUsuario_IdUsuario(id).stream()
                .map(f -> new FavoritoDTO(id, f.getId().getIdPublicacion())).toList();
    }

    @Transactional
    public FavoritoDTO crear(Long usuario, Long publicacion) {
        agregar(usuario, publicacion);
        return new FavoritoDTO(usuario, publicacion);
    }

    @Transactional
    public void eliminar(Long usuario, Long publicacion) {
        quitar(usuario, publicacion);
    }

    public List<FichaCatalogo> listar(long idUsuario, int pagina, int limite) {
        ValidacionCatalogo.id(idUsuario, "El usuario");
        return favoritos.listar(idUsuario, ACTIVA, ValidacionCatalogo.pagina(pagina, limite))
                .stream().map(FichaCatalogo::desde).toList();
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
