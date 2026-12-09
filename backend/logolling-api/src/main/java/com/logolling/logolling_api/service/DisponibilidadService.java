package com.logolling.logolling_api.service;

import com.logolling.logolling_api.dto.DisponibilidadDto;
import com.logolling.logolling_api.entity.*;
import com.logolling.logolling_api.repository.DisponibilidadSemanalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class DisponibilidadService {
    private final CatalogoService catalogo;
    private final DisponibilidadSemanalRepository franjas;
    private final Clock reloj;

    public DisponibilidadService(CatalogoService catalogo, DisponibilidadSemanalRepository franjas, Clock reloj) {
        this.catalogo = catalogo;
        this.franjas = franjas;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public DisponibilidadDto actualDePublicacion(long id) {
        long idUsuario = catalogo.buscarActiva(id).getIdUsuario();
        ZonedDateTime ahora = ZonedDateTime.now(reloj);
        byte dia = (byte) ahora.getDayOfWeek().getValue();
        var hora = ahora.toLocalTime().truncatedTo(ChronoUnit.HOURS);
        var clave = new DisponibilidadSemanalId(idUsuario, dia, hora);
        var estado = franjas.findById(clave).map(DisponibilidadSemanal::getEstado)
                .orElse(EstadoDisponibilidad.NO_DISPONIBLE);
        return new DisponibilidadDto(dia, hora.toString(), reloj.getZone().getId(), estado);
    }
}
