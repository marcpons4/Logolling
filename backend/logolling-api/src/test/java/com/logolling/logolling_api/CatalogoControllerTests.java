package com.logolling.logolling_api;

import com.logolling.logolling_api.controller.*;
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
import java.util.Set;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CatalogoControllerTests {
    private final TiposServicioRepository tipos = mock(TiposServicioRepository.class);
    private final PublicacionesRepository publicaciones = mock(PublicacionesRepository.class);
    private final DisponibilidadSemanalRepository franjas = mock(DisponibilidadSemanalRepository.class);
    private final TiposServicio tipo = mock(TiposServicio.class);
    private final Publicaciones publicacion = mock(Publicaciones.class);
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        when(tipo.getIdTipoServicio()).thenReturn(3);
        when(tipo.getNombre()).thenReturn("Tecnología");
        when(tipo.getIcono()).thenReturn("tecnologia");
        when(publicacion.getIdPublicacion()).thenReturn(8_000_000_000L);
        when(publicacion.getUsuario()).thenReturn(mock(Usuarios.class));
        when(publicacion.getUsuario().getIdUsuario()).thenReturn(2L);
        when(publicacion.getTiposServicio()).thenReturn(Set.of(tipo));
        when(publicacion.getTitulo()).thenReturn("Clases de Java");
        when(publicacion.getDescripcion()).thenReturn("Programación");
        when(publicacion.getModalidad()).thenReturn(Publicaciones.Modalidad.ONLINE);
        when(publicacion.getEstado()).thenReturn(Publicaciones.Estado.ACTIVA);
        var catalogo = new CatalogoService(publicaciones);
        var reloj = Clock.fixed(Instant.parse("2026-12-07T08:30:00Z"), ZoneId.of("Europe/Madrid"));
        mvc = MockMvcBuilders.standaloneSetup(
                new TiposServicioController(new TiposServicioService(tipos)),
                new PublicacionesController(mock(PublicacionesService.class), catalogo,
                        new DisponibilidadService(catalogo, franjas, reloj)))
                .setControllerAdvice(new ManejadorErrores()).build();
    }

    @Test
    void devuelveCategoriasDelRepositorio() throws Exception {
        when(tipos.findAll(Sort.by("nombre", "idTipoServicio"))).thenReturn(List.of(tipo));
        mvc.perform(get("/api/tipos-servicio")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Tecnología"));
    }

    @Test
    void combinaBusquedaLiteralCategoriaYPagina() throws Exception {
        var solicitud = PageRequest.of(1, 2);
        when(publicaciones.buscar(Publicaciones.Estado.ACTIVA, null, false, List.of(3, 5), "%Java!_%", 17L, solicitud))
                .thenReturn(new SliceImpl<>(List.of(publicacion), solicitud, true));
        mvc.perform(get("/api/publicaciones").param("texto", " Java_ ").param("categoria", "3", "5").param("semilla", "17")
                        .param("pagina", "1").param("limite", "2"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.haySiguiente").value(true))
                .andExpect(jsonPath("$.pagina").value(1))
                .andExpect(jsonPath("$.elementos[0].id").value(8_000_000_000L))
                .andExpect(jsonPath("$.elementos[0].tiposServicio[0].icono").value("tecnologia"))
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
        when(publicaciones.findByIdPublicacionAndEstado(8_000_000_000L, Publicaciones.Estado.ACTIVA))
                .thenReturn(Optional.of(publicacion));
        mvc.perform(get("/api/publicaciones/8000000000")).andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Clases de Java"));
        mvc.perform(get("/api/publicaciones/999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/favoritos")).andExpect(status().isNotFound());
    }

    @Test
    void usaDiaLocalYHoraTruncadaConAusenciaNoDisponible() throws Exception {
        when(publicaciones.findByIdPublicacionAndEstado(1L, Publicaciones.Estado.ACTIVA)).thenReturn(Optional.of(publicacion));
        mvc.perform(get("/api/publicaciones/1/disponibilidad")).andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("NO_DISPONIBLE"))
                .andExpect(jsonPath("$.diaSemana").value(1))
                .andExpect(jsonPath("$.hora").value("09:00"));
        verify(franjas).findById(new DisponibilidadSemanalId(2L, (byte) 1, LocalTime.of(9, 0)));
    }
}
