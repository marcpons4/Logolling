package com.logolling.logolling_api.repository;

import com.logolling.logolling_api.entity.Servicios;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface ServiciosRepository extends JpaRepository<Servicios, Long> {
    List<Servicios> findBySolicitante_IdUsuario(Long idSolicitante);

    List<Servicios> findByPublicacion_Usuario_IdUsuario(Long idPropietario);

    // La consulta ya limita los resultados a mis dos papeles y trae la valoración si existe.
    @Query("""
            select s from Servicios s
            join fetch s.publicacion p
            join fetch p.usuario propietario
            join fetch p.tipoServicio
            join fetch s.solicitante solicitante
            left join fetch s.valoracion
            where s.estado = :estado
              and propietario.idUsuario <> solicitante.idUsuario
              and (propietario.idUsuario = :usuario or solicitante.idUsuario = :usuario)
            order by s.fechaServicio desc nulls last, s.idServicio desc
            """)
    List<Servicios> historial(Long usuario, Servicios.Estado estado);

    Optional<Servicios> findFirstByPublicacion_IdPublicacionAndSolicitante_IdUsuarioOrderByIdServicioDesc(Long publicacion, Long solicitante);
    boolean existsByPublicacion_IdPublicacionAndEstadoIn(Long id, List<Servicios.Estado> estados);

    // Las escrituras del mismo servicio esperan a que termine la transacción anterior.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Servicios s where s.idServicio = :id")
    Optional<Servicios> buscarParaEscritura(Long id);
}
