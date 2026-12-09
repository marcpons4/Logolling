package com.logolling.logolling_api;

import com.logolling.logolling_api.controller.CatalogoController;
import com.logolling.logolling_api.entity.*;
import com.logolling.logolling_api.exception.ManejadorErrores;
import com.logolling.logolling_api.repository.*;
import com.logolling.logolling_api.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.*;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CatalogoControllerTests {
    private final TipoServicioRepository tipos = mock(TipoServicioRepository.class);
    private final PublicacionRepository publicaciones = mock(PublicacionRepository.class);
    private final DisponibilidadSemanalRepository franjas = mock(DisponibilidadSemanalRepository.class);
    private final TipoServicio tipo = mock(TipoServicio.class);
    private final Publicacion publicacion = mock(Publicacion.class);
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        when(tipo.getId()).thenReturn(3);
        when(tipo.getNombre()).thenReturn("Tecnología");
        when(tipo.getIcono()).thenReturn("tecnologia");
        when(publicacion.getId()).thenReturn(8_000_000_000L);
        when(publicacion.getIdUsuario()).thenReturn(2L);
        when(publicacion.getTipoServicio()).thenReturn(tipo);
        when(publicacion.getTitulo()).thenReturn("Clases de Java");
        when(publicacion.getDescripcion()).thenReturn("Programación");
        when(publicacion.getModalidad()).thenReturn(Modalidad.ONLINE);
        when(publicacion.getEstado()).thenReturn(EstadoPublicacion.ACTIVA);
        var catalogo = new CatalogoService(tipos, publicaciones);
        var reloj = Clock.fixed(Instant.parse("2026-12-07T08:30:00Z"), ZoneId.of("Europe/Madrid"));
        mvc = MockMvcBuilders.standaloneSetup(new CatalogoController(catalogo,
                new DisponibilidadService(catalogo, franjas, reloj)))
                .setControllerAdvice(new ManejadorErrores()).build();
    }

    @Test
    void devuelveCategoriasDelRepositorio() throws Exception {
        when(tipos.findAll(Sort.by("nombre", "id"))).thenReturn(List.of(tipo));
        mvc.perform(get("/api/tipos-servicio")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Tecnología"));
    }

    @Test
    void combinaBusquedaLiteralCategoriaYPagina() throws Exception {
        var solicitud = PageRequest.of(1, 2);
        when(publicaciones.buscar(EstadoPublicacion.ACTIVA, 3, "%Java!_%", solicitud))
                .thenReturn(new SliceImpl<>(List.of(publicacion), solicitud, true));
        mvc.perform(get("/api/publicaciones").param("texto", " Java_ ").param("categoria", "3")
                        .param("pagina", "1").param("limite", "2"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.haySiguiente").value(true))
                .andExpect(jsonPath("$.pagina").value(1))
                .andExpect(jsonPath("$.elementos[0].id").value(8_000_000_000L))
                .andExpect(jsonPath("$.elementos[0].tipoServicio.icono").value("tecnologia"))
                .andExpect(jsonPath("$.elementos[0].estado").value("ACTIVA"))
                .andExpect(jsonPath("$.elementos[0].contrasenaHash").doesNotExist());
    }

    @Test
    void rechazaPaginacionCategoriaEIdInvalidos() throws Exception {
        mvc.perform(get("/api/publicaciones").param("limite", "0"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.estado").value(400));
        mvc.perform(get("/api/publicaciones").param("categoria", "-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/publicaciones").param("pagina", "-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/publicaciones/texto")).andExpect(status().isBadRequest());
        verifyNoInteractions(publicaciones);
    }

    @Test
    void detalleDevuelveActivaYOcultaInexistentes() throws Exception {
        when(publicaciones.findByIdAndEstado(8_000_000_000L, EstadoPublicacion.ACTIVA))
                .thenReturn(Optional.of(publicacion));
        mvc.perform(get("/api/publicaciones/8000000000")).andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Clases de Java"));
        mvc.perform(get("/api/publicaciones/999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/favoritos")).andExpect(status().isNotFound());
    }

    @Test
    void usaDiaLocalYHoraTruncadaConAusenciaNoDisponible() throws Exception {
        when(publicaciones.findByIdAndEstado(1L, EstadoPublicacion.ACTIVA)).thenReturn(Optional.of(publicacion));
        mvc.perform(get("/api/publicaciones/1/disponibilidad")).andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("NO_DISPONIBLE"))
                .andExpect(jsonPath("$.diaSemana").value(1))
                .andExpect(jsonPath("$.hora").value("09:00"));
        verify(franjas).findById(new DisponibilidadSemanalId(2L, (byte) 1, LocalTime.of(9, 0)));
    }
}
