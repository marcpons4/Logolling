package com.logolling.logolling_api.service;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.*;
import com.logolling.logolling_api.exception.*;
import com.logolling.logolling_api.repository.MensajesRepository;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@Transactional
public class MensajesService {
    private final MensajesRepository repo;
    private final ConversacionesService conversaciones;
    private final ImagenesMensajes imagenes;

    public MensajesService(MensajesRepository repo, ConversacionesService conversaciones, ImagenesMensajes imagenes) {
        this.repo = repo;
        this.conversaciones = conversaciones;
        this.imagenes = imagenes;
    }

    private MensajeDTO dto(Mensajes m) {
        String imagen = m.getImagen() == null ? null : "api/mensajes/" + m.getIdMensaje() + "/imagen";
        return new MensajeDTO(m.getIdMensaje(), m.getConversacion().getIdConversacion(), m.getEmisor().getIdUsuario(),
                m.getContenido(), m.getFechaEnvio(), m.isLeido(), imagen);
    }

    @Transactional(readOnly = true)
    public List<MensajeDTO> listarConversacion(Long id, Long usuario, Long antesDe, Long despuesDe, Integer limite) {
        conversaciones.autorizada(id, usuario);
        if ((limite != null && (limite < 1 || limite > 100)) || (antesDe != null && antesDe <= 0)
                || (despuesDe != null && (despuesDe < 0 || antesDe != null || limite != null)))
            throw new ErrorApi(HttpStatus.BAD_REQUEST, "Cursores o límite de mensajes incorrectos");
        // La consulta toma los últimos N. Android los recibe del más antiguo al más reciente.
        Pageable pagina = limite == null ? Pageable.unpaged() : PageRequest.of(0, limite);
        return repo.consultar(id, antesDe, despuesDe, pagina).reversed().stream().map(this::dto).toList();
    }

    public MensajeDTO crear(CrearMensajeDTO datos, Long usuario) {
        // El campo se conserva por compatibilidad, pero el emisor real viene del token.
        if (!usuario.equals(datos.idEmisor())) throw new AccessDeniedException("El emisor no coincide con la sesión");
        Conversaciones chat = conversaciones.autorizada(datos.idConversacion(), usuario);
        return guardar(chat, usuario, datos.contenido().strip(), null);
    }

    public MensajeDTO subir(Long id, Long usuario, MultipartFile imagen) {
        Conversaciones chat = conversaciones.autorizada(id, usuario);
        String nombre = imagenes.guardar(imagen);
        // El disco no participa en la transacción de MySQL. Limpiamos si falla el guardado.
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int estado) {
                if (estado == STATUS_ROLLED_BACK) imagenes.descartar(nombre);
            }
        });
        return guardar(chat, usuario, "", nombre);
    }

    private MensajeDTO guardar(Conversaciones chat, Long usuario, String texto, String imagen) {
        Mensajes mensaje = new Mensajes();
        mensaje.setConversacion(chat);
        mensaje.setEmisor(conversaciones.participante(chat, usuario));
        mensaje.setContenido(texto);
        mensaje.setImagen(imagen);
        return dto(repo.save(mensaje));
    }

    @Transactional(readOnly = true)
    public Resource imagen(Long id, Long usuario) {
        return imagenes.abrir(mensajeAutorizado(id, usuario).getImagen());
    }

    private Mensajes mensajeAutorizado(Long id, Long usuario) {
        Mensajes mensaje = repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Mensaje no encontrado"));
        conversaciones.participante(mensaje.getConversacion(), usuario);
        return mensaje;
    }

    public void marcarLeido(Long id, Long usuario) {
        Mensajes mensaje = mensajeAutorizado(id, usuario);
        if (mensaje.getEmisor().getIdUsuario().equals(usuario))
            throw new AccessDeniedException("Solo el destinatario puede confirmar la lectura");
        mensaje.setLeido(true);
    }

    public void marcarRecibidos(Long id, Long usuario, Long hasta) {
        conversaciones.autorizada(id, usuario);
        repo.marcarRecibidos(id, usuario, hasta);
    }
}
