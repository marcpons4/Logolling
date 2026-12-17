package com.logolling.logolling_api.service;

import com.logolling.logolling_api.dto.CrearConversacionDTO;
import com.logolling.logolling_api.dto.CrearMensajeDTO;
import com.logolling.logolling_api.entity.*;
import com.logolling.logolling_api.exception.ErrorApi;
import com.logolling.logolling_api.exception.RecursoNoEncontradoException;
import com.logolling.logolling_api.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.util.ReflectionTestUtils.setField;

class MensajesServiceTests {
    private final ConversacionesRepository chats = mock(ConversacionesRepository.class);
    private final MensajesRepository mensajes = mock(MensajesRepository.class);
    private final ConversacionesService conversaciones = new ConversacionesService(chats,
            mock(PublicacionesRepository.class), mock(UsuariosRepository.class));
    private final Usuarios autor = new Usuarios();
    private final Usuarios interesado = new Usuarios();
    private final Conversaciones chat = new Conversaciones();
    private ImagenesMensajes imagenes;
    private MensajesService servicio;
    @TempDir Path carpeta;

    @BeforeEach
    void preparar() {
        setField(autor, "idUsuario", 300L);
        setField(interesado, "idUsuario", 987L);
        setField(chat, "idConversacion", 57L);
        Publicaciones publicacion = new Publicaciones();
        publicacion.setUsuario(autor);
        chat.setPublicacion(publicacion);
        chat.setInteresado(interesado);
        when(chats.findById(57L)).thenReturn(Optional.of(chat));
        imagenes = new ImagenesMensajes(carpeta.toString());
        servicio = new MensajesService(mensajes, conversaciones, imagenes);
    }

    private Mensajes mensaje(long id, Usuarios emisor) {
        Mensajes mensaje = new Mensajes();
        setField(mensaje, "idMensaje", id);
        mensaje.setConversacion(chat);
        mensaje.setEmisor(emisor);
        mensaje.setContenido("Texto");
        return mensaje;
    }

    @Test
    void impideSuplantarAlInteresadoOAlEmisor() {
        assertThrows(AccessDeniedException.class, () -> conversaciones.listarInteresado(987L, 300L));
        assertThrows(AccessDeniedException.class, () -> conversaciones.crear(new CrearConversacionDTO(2L, 987L), 300L));
        assertThrows(AccessDeniedException.class, () -> servicio.crear(new CrearMensajeDTO(57L, 300L, "Hola"), 987L));
        verifyNoInteractions(mensajes);
    }

    @Test
    void ambosParticipantesPuedenEnviarYConsultarPaginasEnOrdenCronologico() {
        when(mensajes.save(any())).thenAnswer(inv -> inv.getArgument(0));
        assertEquals(300L, servicio.crear(new CrearMensajeDTO(57L, 300L, "Hola"), 300L).idEmisor());
        assertEquals(987L, servicio.crear(new CrearMensajeDTO(57L, 987L, "Hola"), 987L).idEmisor());
        when(mensajes.consultar(57L, 12L, null, PageRequest.of(0, 2)))
                .thenReturn(List.of(mensaje(11, autor), mensaje(9, interesado)));
        var pagina = servicio.listarConversacion(57L, 300L, 12L, null, 2);
        assertEquals(9L, pagina.getFirst().idMensaje());
        assertEquals(300L, pagina.getLast().idEmisor());
        assertThrows(ErrorApi.class, () -> servicio.listarConversacion(57L, 300L, null, null, 101));
    }

    @Test
    void unTerceroNoPuedeLeerEnviarAdjuntarNiMarcar() {
        when(mensajes.findById(5L)).thenReturn(Optional.of(mensaje(5, autor)));
        assertThrows(AccessDeniedException.class, () -> servicio.listarConversacion(57L, 4L, null, null, null));
        assertThrows(AccessDeniedException.class, () -> servicio.crear(new CrearMensajeDTO(57L, 4L, "Hola"), 4L));
        assertThrows(AccessDeniedException.class, () -> servicio.subir(57L, 4L, null));
        assertThrows(AccessDeniedException.class, () -> servicio.imagen(5L, 4L));
        assertThrows(AccessDeniedException.class, () -> servicio.marcarLeido(5L, 4L));
        assertThrows(AccessDeniedException.class, () -> servicio.marcarRecibidos(57L, 4L, 5L));
        verify(mensajes, never()).save(any());
    }

    @Test
    void soloElDestinatarioConfirmaLaLectura() {
        Mensajes recibido = mensaje(5, autor);
        when(mensajes.findById(5L)).thenReturn(Optional.of(recibido));
        assertThrows(AccessDeniedException.class, () -> servicio.marcarLeido(5L, 300L));
        assertFalse(recibido.isLeido());
        servicio.marcarLeido(5L, 987L);
        assertTrue(recibido.isLeido());
        servicio.marcarRecibidos(57L, 987L, 8L);
        verify(mensajes).marcarRecibidos(57L, 987L, 8L);
    }

    private MockMultipartFile imagen(String formato, String tipo, int ancho) throws IOException {
        var salida = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(ancho, 4, BufferedImage.TYPE_INT_RGB), formato, salida);
        return new MockMultipartFile("imagen", "../../foto.jpg", tipo, salida.toByteArray());
    }

    @Test
    void reconoceElFormatoRealYRechazaArchivosInvalidos() throws IOException {
        assertThrows(ErrorApi.class, () -> imagenes.guardar(imagen("png", "image/jpeg", 2)));
        assertThrows(ErrorApi.class, () -> imagenes.guardar(imagen("png", "image/png", 8193)));
        var falso = new MockMultipartFile("imagen", "foto.png", "image/png", new byte[]{1, 2, 3});
        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, assertThrows(ErrorApi.class, () -> imagenes.guardar(falso)).getEstado());
        var grande = new MockMultipartFile("imagen", new byte[5 * 1024 * 1024 + 1]);
        assertEquals(HttpStatus.CONTENT_TOO_LARGE, assertThrows(ErrorApi.class, () -> imagenes.guardar(grande)).getEstado());
        assertThrows(RecursoNoEncontradoException.class, () -> imagenes.abrir("../fuera.png"));
    }

    @Test
    void conservaSoloReferenciasUnicasYPermiteLeerAlOtroParticipante() throws IOException {
        var foto = imagen("jpg", "image/jpeg", 6);
        String nombre = imagenes.guardar(foto);
        assertNotEquals(nombre, imagenes.guardar(foto));
        assertEquals(carpeta, carpeta.resolve(nombre).getParent());
        Mensajes recibido = mensaje(5, autor);
        recibido.setImagen(nombre);
        when(mensajes.findById(5L)).thenReturn(Optional.of(recibido));
        assertArrayEquals(foto.getBytes(), servicio.imagen(5L, 987L).getContentAsByteArray());
        assertThrows(AccessDeniedException.class, () -> servicio.imagen(5L, 4L));
    }

    @Test
    void devuelveLaRutaProtegidaYDescartaElFicheroSiMySqlRevierte() throws IOException {
        when(mensajes.save(any())).thenAnswer(inv -> {
            Mensajes nuevo = inv.getArgument(0);
            setField(nuevo, "idMensaje", 28L);
            assertTrue(Files.exists(carpeta.resolve(nuevo.getImagen())));
            assertEquals("", nuevo.getContenido());
            return nuevo;
        });
        TransactionSynchronizationManager.initSynchronization();
        try {
            var respuesta = servicio.subir(57L, 300L, imagen("png", "image/png", 4));
            assertEquals("api/mensajes/28/imagen", respuesta.imagen());
            TransactionSynchronizationManager.getSynchronizations().forEach(
                    callback -> callback.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
            try (var archivos = Files.list(carpeta)) {
                assertEquals(0, archivos.count());
            }
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }
}
