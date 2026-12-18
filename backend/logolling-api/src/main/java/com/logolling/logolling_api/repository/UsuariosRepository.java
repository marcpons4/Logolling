package com.logolling.logolling_api.repository;

import com.logolling.logolling_api.entity.Usuarios;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface UsuariosRepository extends JpaRepository<Usuarios, Long> {
    Optional<Usuarios> findByEmail(String email);

    boolean existsByEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Usuarios u where u.idUsuario = :id")
    Optional<Usuarios> bloquear(Long id);

    @Query("select u.fotoPerfil from Usuarios u where u.fotoPerfil is not null")
    List<String> fotosGuardadas();
}
