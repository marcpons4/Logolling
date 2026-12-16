package com.logolling.logolling_api.repository;

import com.logolling.logolling_api.entity.*;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import java.util.List;


public interface FavoritosRepository extends JpaRepository<Favoritos, FavoritoId> {
    @Query("""
            select p from Favoritos f join f.publicacion p join fetch p.tipoServicio
            where f.id.idUsuario = :idUsuario and p.estado = :estado
            order by p.idPublicacion desc
            """)
    List<Publicaciones> listar(Long idUsuario, Publicaciones.Estado estado, Pageable pagina);

    // La PK compuesta resuelve dos altas simultáneas sin un previo exists que pueda quedar obsoleto.
    @Modifying
    @Query(value = """
            insert into favoritos (id_usuario, id_publicacion) values (:idUsuario, :idPublicacion)
            on duplicate key update id_publicacion = favoritos.id_publicacion
            """, nativeQuery = true)
    void agregar(Long idUsuario, Long idPublicacion);

    @Modifying
    @Query("delete from Favoritos f where f.id.idUsuario = :idUsuario and f.id.idPublicacion = :idPublicacion")
    void quitar(Long idUsuario, Long idPublicacion);

    List<Favoritos> findByUsuario_IdUsuario(Long idUsuario);

    boolean existsByUsuario_IdUsuarioAndPublicacion_IdPublicacion(Long idUsuario, Long idPublicacion);

    void deleteByUsuario_IdUsuarioAndPublicacion_IdPublicacion(Long idUsuario, Long idPublicacion);
}
