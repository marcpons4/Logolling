package com.logolling.logolling_api.repository;

import com.logolling.logolling_api.entity.TiposServicio;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TiposServicioRepository extends JpaRepository<TiposServicio, Integer> {
    boolean existsByNombre(String nombre);
}
