package com.logolling.logolling_api.repository;

import com.logolling.logolling_api.entity.Mensajes;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MensajesRepository extends JpaRepository<Mensajes, Long> {
    List<Mensajes> findByConversacion_IdConversacionOrderByFechaEnvioAsc(Long idConversacion);
}
