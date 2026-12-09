package com.logolling.logolling_api.repository;

import com.logolling.logolling_api.entity.Publicaciones;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PublicacionesRepository extends JpaRepository<Publicaciones, Long> {
    List<Publicaciones> findByUsuario_IdUsuario(Long idUsuario);

    List<Publicaciones> findByEstado(Publicaciones.Estado estado);
}
