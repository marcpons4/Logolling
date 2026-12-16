package com.logolling.logolling_api.repository;

import com.logolling.logolling_api.entity.Usuarios;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuariosRepository extends JpaRepository<Usuarios, Long> {
    Optional<Usuarios> findByEmail(String email);

    boolean existsByEmail(String email);
}
