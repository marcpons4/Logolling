package com.logolling.logolling_api.repository;

import com.logolling.logolling_api.entity.Publicaciones;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PublicacionesRepository extends JpaRepository<Publicaciones, Long> {
    @Query("""
            select p from Publicaciones p join fetch p.tipoServicio t
            where p.estado = :estado
              and (:categoria is null or t.idTipoServicio = :categoria)
              and (:patron is null or lower(p.titulo) like lower(:patron) escape '!'
                   or lower(p.descripcion) like lower(:patron) escape '!')
            order by p.idPublicacion desc
            """)
    Slice<Publicaciones> buscar(Publicaciones.Estado estado, Integer categoria, String patron, Pageable pagina);

    @EntityGraph(attributePaths = "tipoServicio")
    Optional<Publicaciones> findByIdPublicacionAndEstado(Long id, Publicaciones.Estado estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Publicaciones p where p.idPublicacion = :id")
    Optional<Publicaciones> bloquear(Long id);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select p from Publicaciones p where p.idPublicacion = :id and p.estado = :estado")
    Optional<Publicaciones> bloquearActiva(Long id, Publicaciones.Estado estado);

    List<Publicaciones> findByUsuario_IdUsuario(Long idUsuario);

    List<Publicaciones> findByEstadoOrUsuario_IdUsuario(Publicaciones.Estado estado, Long usuario);

    List<Publicaciones> findByUsuario_IdUsuarioAndEstado(Long usuario, Publicaciones.Estado estado);

    List<Publicaciones> findByEstado(Publicaciones.Estado estado);
}
