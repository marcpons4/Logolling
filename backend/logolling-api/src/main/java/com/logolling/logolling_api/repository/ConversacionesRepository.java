package com.logolling.logolling_api.repository;

import com.logolling.logolling_api.dto.ConversacionDTO;
import com.logolling.logolling_api.entity.Conversaciones;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ConversacionesRepository extends JpaRepository<Conversaciones, Long> {
    Optional<Conversaciones> findByPublicacion_IdPublicacionAndInteresado_IdUsuario(Long idPublicacion,
            Long idInteresado);

    // Una consulta para toda la bandeja. Si dos mensajes coinciden en el segundo, gana el mayor ID.
    // Los LEFT JOIN conservan los chats vacíos. Tanto escribir como cambiar el acuerdo cuenta como actividad.
    @Query("""
            select new com.logolling.logolling_api.dto.ConversacionDTO(
                c.idConversacion, p.idPublicacion, i.idUsuario,
                case when i.idUsuario = :usuario then a.idUsuario else i.idUsuario end,
                case when i.idUsuario = :usuario then a.nombre else i.nombre end,
                case when i.idUsuario = :usuario then a.apellidos else i.apellidos end,
                case when i.idUsuario = :usuario then a.fotoPerfil else i.fotoPerfil end,
                case when m.imagen is null then m.contenido else 'Imagen' end, case when s.ultimaActividad is not null and (m.fechaEnvio is null or s.ultimaActividad > m.fechaEnvio) then s.ultimaActividad else m.fechaEnvio end,
                (select count(r) from Mensajes r where r.conversacion = c
                    and r.emisor.idUsuario <> :usuario and r.leido = false), p.titulo, s.estado)
            from Conversaciones c
            join c.interesado i join c.publicacion p join p.usuario a
            left join c.mensajes m on m.idMensaje = (
                select u.idMensaje from Mensajes u where u.conversacion = c
                order by u.fechaEnvio desc, u.idMensaje desc limit 1)
            left join Servicios s on s.publicacion = p and s.solicitante = i and s.idServicio = (
                select max(a2.idServicio) from Servicios a2 where a2.publicacion = p and a2.solicitante = i)
            where (i.idUsuario = :usuario or (:soloInteresado = false and a.idUsuario = :usuario))
                and (:id is null or c.idConversacion = :id)
            order by case when s.ultimaActividad is not null and (m.fechaEnvio is null or s.ultimaActividad > m.fechaEnvio) then s.ultimaActividad else m.fechaEnvio end desc nulls last, m.idMensaje desc, c.idConversacion desc
            """)
    List<ConversacionDTO> bandeja(Long usuario, boolean soloInteresado, Long id);
}
