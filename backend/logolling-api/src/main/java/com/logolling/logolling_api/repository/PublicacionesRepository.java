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
    // EXISTS deja una fila por publicación antes de que Spring aplique la paginación.
    @Query("""
            select p from Publicaciones p join fetch p.usuario
            where p.estado = :estado
              and (:usuario is null or p.usuario.idUsuario <> :usuario)
              and (:sinCategorias = true or exists (
                  select 1 from Publicaciones ficha join ficha.tiposServicio tipo
                  where ficha.idPublicacion = p.idPublicacion and tipo.idTipoServicio in :categorias
              ))
              and (:patron is null or lower(p.titulo) like lower(:patron) escape '!'
                   or lower(p.descripcion) like lower(:patron) escape '!')
            order by mod(mod(mod(p.idPublicacion, 2147483647L) * mod(p.idPublicacion, 2147483647L),
                             2147483647L) * :semilla, 2147483647L), p.idPublicacion desc
            """)
    Slice<Publicaciones> buscar(Publicaciones.Estado estado, Long usuario, boolean sinCategorias,
                                List<Integer> categorias, String patron, long semilla, Pageable pagina);

    @EntityGraph(attributePaths = {"tiposServicio", "usuario"})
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

    Optional<Publicaciones> findFirstByImagenIn(List<String> imagenes);

    // Incluye el borrado lógico, que conserva su archivo y sus referencias históricas.
    @Query("select p.imagen from Publicaciones p where p.imagen is not null")
    List<String> imagenesGuardadas();
}
