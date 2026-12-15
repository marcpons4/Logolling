package com.logolling.logolling_api.repository;

import com.logolling.logolling_api.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FavoritosRepository extends JpaRepository<Favoritos, FavoritoId> {
    List<Favoritos> findByUsuario_IdUsuario(Long idUsuario);

    boolean existsByUsuario_IdUsuarioAndPublicacion_IdPublicacion(Long idUsuario, Long idPublicacion);

    void deleteByUsuario_IdUsuarioAndPublicacion_IdPublicacion(Long idUsuario, Long idPublicacion);
}
