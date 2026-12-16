package com.logolling.logolling_api.repository;

import com.logolling.logolling_api.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DisponibilidadSemanalRepository extends JpaRepository<DisponibilidadSemanal, DisponibilidadSemanalId> {
    List<DisponibilidadSemanal> findByUsuario_IdUsuario(Long idUsuario);
}
