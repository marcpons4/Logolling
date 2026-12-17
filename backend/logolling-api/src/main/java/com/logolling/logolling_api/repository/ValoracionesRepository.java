package com.logolling.logolling_api.repository;

import com.logolling.logolling_api.entity.Valoraciones;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ValoracionesRepository extends JpaRepository<Valoraciones, Long> {
    interface Resumen {
        Double getMedia();
        long getTotal();
    }

    // Cada servicio valorado cuenta una vez, aunque el prestador tenga varias ofertas.
    @org.springframework.data.jpa.repository.Query("""
        select avg(v.puntuacion) as media, count(v) as total from Valoraciones v
        where v.servicio.publicacion.usuario.idUsuario = :id
        """)
    Resumen resumen(Long id);
}
