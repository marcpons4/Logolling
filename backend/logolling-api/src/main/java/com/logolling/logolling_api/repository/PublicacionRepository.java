package com.logolling.logolling_api.repository;

import com.logolling.logolling_api.entity.EstadoPublicacion;
import com.logolling.logolling_api.entity.Publicacion;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface PublicacionRepository extends JpaRepository<Publicacion, Long> {
    @Query("""
            select p from Publicacion p join fetch p.tipoServicio t
            where p.estado = :estado
              and (:categoria is null or t.id = :categoria)
              and (:patron is null or lower(p.titulo) like lower(:patron) escape '!'
                   or lower(p.descripcion) like lower(:patron) escape '!')
            order by p.id desc
            """)
    Slice<Publicacion> buscar(EstadoPublicacion estado, Integer categoria, String patron, Pageable pagina);

    @EntityGraph(attributePaths = "tipoServicio")
    Optional<Publicacion> findByIdAndEstado(Long id, EstadoPublicacion estado);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select p from Publicacion p where p.id = :id and p.estado = :estado")
    Optional<Publicacion> bloquearActiva(Long id, EstadoPublicacion estado);
}
