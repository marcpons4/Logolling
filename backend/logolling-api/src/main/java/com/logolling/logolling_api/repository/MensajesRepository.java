package com.logolling.logolling_api.repository;

import com.logolling.logolling_api.entity.Mensajes;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MensajesRepository extends JpaRepository<Mensajes, Long> {
    // Se pagina por ID para que un envío nuevo no desplace las páginas que el móvil ya leyó.
    @Query("""
            select m from Mensajes m where m.conversacion.idConversacion = :chat
              and (:antesDe is null or m.idMensaje < :antesDe)
              and (:despuesDe is null or m.idMensaje > :despuesDe)
            order by m.idMensaje desc
            """)
    List<Mensajes> consultar(Long chat, Long antesDe, Long despuesDe, Pageable pagina);

    @Query("select m.imagen from Mensajes m where m.imagen is not null")
    List<String> imagenesGuardadas();

    // Solo se confirma la lectura de mensajes recibidos hasta el último que llegó al móvil.
    @Modifying
    @Query("""
            update Mensajes m set m.leido = true
            where m.conversacion.idConversacion = :chat and m.emisor.idUsuario <> :usuario
              and m.idMensaje <= :hasta and m.leido = false
            """)
    void marcarRecibidos(Long chat, Long usuario, Long hasta);
}
