package com.logolling.logolling_api.dto;

import java.time.LocalDateTime;

/** Cada fila de la bandeja describe al otro participante respecto al usuario del JWT. */
public record ConversacionDTO(Long idConversacion, Long idPublicacion, Long idInteresado,
        Long idInterlocutor, String nombre, String apellidos, String fotoPerfil,
        String ultimoMensaje, LocalDateTime fechaUltimoMensaje, Long sinLeer, String titulo, com.logolling.logolling_api.entity.Servicios.Estado estadoAcuerdo) {
    public ConversacionDTO conRutaFoto() {
        return new ConversacionDTO(idConversacion, idPublicacion, idInteresado, idInterlocutor, nombre, apellidos,
                ReferenciaImagen.perfil(idInterlocutor, fotoPerfil), ultimoMensaje, fechaUltimoMensaje,
                sinLeer, titulo, estadoAcuerdo);
    }
}
