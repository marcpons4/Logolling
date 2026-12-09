package com.logolling.logolling_api.repository;

import com.logolling.logolling_api.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServiciosRepository extends JpaRepository<Servicios, Long> {
    List<Servicios> findBySolicitante_IdUsuario(Long idSolicitante);

    List<Servicios> findByPublicacion_Usuario_IdUsuario(Long idPropietario);
}
