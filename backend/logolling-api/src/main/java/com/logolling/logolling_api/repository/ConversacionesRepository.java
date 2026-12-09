package com.logolling.logolling_api.repository;

import com.logolling.logolling_api.entity.Conversaciones;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ConversacionesRepository extends JpaRepository<Conversaciones, Long> {
    Optional<Conversaciones> findByPublicacion_IdPublicacionAndInteresado_IdUsuario(Long idPublicacion,
            Long idInteresado);

    List<Conversaciones> findByInteresado_IdUsuario(Long idInteresado);
}
