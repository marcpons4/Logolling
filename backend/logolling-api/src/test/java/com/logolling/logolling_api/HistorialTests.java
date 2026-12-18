package com.logolling.logolling_api;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.*;
import com.logolling.logolling_api.exception.ReglaNegocioException;
import com.logolling.logolling_api.repository.*;
import com.logolling.logolling_api.service.ServiciosService;
import com.logolling.logolling_api.service.ValoracionesService;
import jakarta.validation.Validation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.*;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HistorialTests {
    private static final long PROPIETARIO = 8_000_000_001L;
    private static final long SOLICITANTE = 8_000_000_002L;
    private static final long AJENO = 8_000_000_003L;
    private static final long ID = 9_000_000_000L;
    private final ServiciosRepository servicios = mock(ServiciosRepository.class);
    private final ValoracionesRepository valoraciones = mock(ValoracionesRepository.class);
    private final Clock reloj = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneId.of("Europe/Madrid"));
    private final ServiciosService historial = new ServiciosService(servicios, mock(PublicacionesRepository.class),
            mock(UsuariosRepository.class), reloj, null);
    private final ValoracionesService puntuaciones = new ValoracionesService(valoraciones, servicios);
    private final Servicios servicio = new Servicios();
    private final CrearValoracionDTO solicitud = new CrearValoracionDTO(ID, (byte) 4, null);

    private static final String FOTO = "48c55c1a-5f8c-42d7-ae0c-86eae06d129d.png";

    private Usuarios usuario(long id, String nombre, String apellidos) {
        Usuarios u = new Usuarios();
        ReflectionTestUtils.setField(u, "idUsuario", id);
        u.setNombre(nombre);
        u.setApellidos(apellidos);
        u.setFotoPerfil(FOTO);
        return u;
    }

    @BeforeEach
    void prepararServicio() {
        Publicaciones oferta = new Publicaciones();
        oferta.setUsuario(usuario(PROPIETARIO, "Ana", "García Ruiz"));
        oferta.getTiposServicio().add(new TiposServicio("Educación", "educacion"));
        oferta.setTitulo("Clases de francés");
        oferta.setEstado(Publicaciones.Estado.FINALIZADA);
        ReflectionTestUtils.setField(servicio, "idServicio", ID);
        servicio.setPublicacion(oferta);
        servicio.setSolicitante(usuario(SOLICITANTE, "Luis", "Pérez León"));
        servicio.setEstado(Servicios.Estado.COMPLETADO);
        when(servicios.findById(ID)).thenReturn(Optional.of(servicio));
        when(servicios.buscarParaEscritura(ID)).thenReturn(Optional.of(servicio));
    }

    @Test
    void cadaParticipanteVeElNombreYLaFotoDelOtroConLaNotaRecibida() {
        when(servicios.historial(PROPIETARIO, Servicios.Estado.COMPLETADO)).thenReturn(List.of(servicio));
        when(servicios.historial(SOLICITANTE, Servicios.Estado.COMPLETADO)).thenReturn(List.of(servicio));
        Valoraciones nota = new Valoraciones();
        nota.setPuntuacion((byte) 4);
        servicio.setValoracion(nota);
        HistorialDTO prestado = historial.historial(PROPIETARIO).getFirst();
        HistorialDTO utilizado = historial.historial(SOLICITANTE).getFirst();
        assertTrue(prestado.prestado());
        assertEquals("Luis", prestado.nombre());
        assertEquals("Pérez León", prestado.apellidos());
        assertEquals("api/usuarios/" + SOLICITANTE + "/foto/" + FOTO, prestado.fotoPerfil());
        assertFalse(utilizado.prestado());
        assertEquals("Ana", utilizado.nombre());
        assertEquals("García Ruiz", utilizado.apellidos());
        assertEquals("api/usuarios/" + PROPIETARIO + "/foto/" + FOTO, utilizado.fotoPerfil());
        assertEquals(ID, utilizado.idServicio());
        assertEquals("Educación", utilizado.categoria());
        assertEquals((byte) 4, prestado.puntuacion());
        assertEquals(prestado.puntuacion(), utilizado.puntuacion());
    }

    @Test
    void protegeLasRutasConIdentificadoresDelCliente() {
        assertThrows(AccessDeniedException.class, () -> historial.obtener(ID, AJENO));
        assertThrows(AccessDeniedException.class, () -> historial.listarPropietario(PROPIETARIO, AJENO));
        assertThrows(AccessDeniedException.class, () -> historial.listarSolicitante(SOLICITANTE, AJENO));
        assertThrows(AccessDeniedException.class, () -> historial.crear(new CrearServicioDTO(1L, SOLICITANTE, null), AJENO));
        assertThrows(AccessDeniedException.class, () -> historial.cambiarEstado(ID, Servicios.Estado.CANCELADO, AJENO));
        assertThrows(AccessDeniedException.class, () -> puntuaciones.obtener(ID, AJENO));
        verifyNoInteractions(valoraciones);
    }

    @Test
    void noPermiteOcultarUnCompletadoNiQueElSolicitanteCompleteSuPropiaPeticion() {
        assertThrows(ReglaNegocioException.class,
                () -> historial.cambiarEstado(ID, Servicios.Estado.CANCELADO, PROPIETARIO));
        servicio.setEstado(Servicios.Estado.PENDIENTE);
        historial.cambiarEstado(ID, Servicios.Estado.ACEPTADO, PROPIETARIO);
        historial.cambiarEstado(ID, Servicios.Estado.EN_CURSO, SOLICITANTE);
        historial.cambiarEstado(ID, Servicios.Estado.COMPLETADO, PROPIETARIO);
        assertEquals(Servicios.Estado.EN_CURSO, historial.cambiarEstado(ID, Servicios.Estado.COMPLETADO, PROPIETARIO).estado());
        var dto = historial.cambiarEstado(ID, Servicios.Estado.COMPLETADO, SOLICITANTE);
        assertEquals(LocalDateTime.now(reloj), dto.fechaServicio());
    }

    @Test
    void noPermiteValorarASujetosAjenosNiAlPropietarioNiCrearDuplicados() {
        assertThrows(AccessDeniedException.class, () -> puntuaciones.crear(solicitud, AJENO));
        assertThrows(AccessDeniedException.class, () -> puntuaciones.crear(solicitud, PROPIETARIO));
        servicio.setEstado(Servicios.Estado.ACEPTADO);
        assertThrows(ReglaNegocioException.class, () -> puntuaciones.crear(solicitud, SOLICITANTE));
        servicio.setEstado(Servicios.Estado.COMPLETADO);
        when(valoraciones.existsById(ID)).thenReturn(true);
        assertThrows(ReglaNegocioException.class, () -> puntuaciones.crear(solicitud, SOLICITANTE));
        verify(valoraciones, never()).saveAndFlush(any());
    }

    @Test
    void dtoSoloAceptaPuntuacionesDeUnaACincoEstrellas() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            for (byte puntos = 0; puntos <= 6; puntos++) {
                var dto = new CrearValoracionDTO(ID, puntos, null);
                assertEquals(puntos >= 1 && puntos <= 5, factory.getValidator().validate(dto).isEmpty());
            }
        }
    }
}
