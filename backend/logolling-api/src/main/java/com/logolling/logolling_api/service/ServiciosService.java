package com.logolling.logolling_api.service;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.*;
import com.logolling.logolling_api.exception.*;
import com.logolling.logolling_api.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ServiciosService {
    private final ServiciosRepository repo;
    private final PublicacionesRepository publicaciones;
    private final UsuariosRepository usuarios;
    public static final List<Servicios.Estado> ACTIVOS = List.of(Servicios.Estado.PENDIENTE, Servicios.Estado.ACEPTADO, Servicios.Estado.EN_CURSO);
    private final ConversacionesService chats;
    private final Clock reloj;

    public ServiciosService(ServiciosRepository r, PublicacionesRepository p, UsuariosRepository u, Clock reloj, ConversacionesService chats) {
        this.chats = chats;
        repo = r;
        publicaciones = p;
        usuarios = u;
        this.reloj = reloj;
    }

    // MySQL guarda estas fechas con precisión de segundos. Un reintento recibe la misma fecha.
    private LocalDateTime ahora() {
        return LocalDateTime.now(reloj).withNano(0);
    }

    private ServicioDTO dto(Servicios s) {
        return new ServicioDTO(s.getIdServicio(), s.getPublicacion().getIdPublicacion(),
                s.getSolicitante().getIdUsuario(), s.getEstado(), s.getFechaServicio(), s.isFinSolicitante(), s.isFinPrestador(), s.getFechaSolicitud(), s.getFechaInicio());
    }

    /** Los servicios se conservan aunque la publicación ya no esté activa en el catálogo. */
    @Transactional(readOnly = true)
    public List<HistorialDTO> historial(Long usuario) {
        return repo.historial(usuario, Servicios.Estado.COMPLETADO).stream().map(s -> {
            Publicaciones p = s.getPublicacion();
            Usuarios propietario = p.getUsuario();
            Usuarios solicitante = s.getSolicitante();
            // Si la publicación es mía, muestro al solicitante. Si la utilicé, muestro al autor.
            boolean prestado = propietario.getIdUsuario().equals(usuario);
            Usuarios otro = prestado ? solicitante : propietario;
            Valoraciones valoracion = s.getValoracion();
            return new HistorialDTO(s.getIdServicio(), p.getIdPublicacion(), solicitante.getIdUsuario(),
                    propietario.getIdUsuario(), prestado, p.getTitulo(), p.getDescripcion(),
                    p.getTiposServicio().stream().map(TiposServicio::getNombre).sorted()
                            .collect(java.util.stream.Collectors.joining(" · ")),
                    s.getFechaServicio(), otro.getNombre(), otro.getApellidos(),
                    ReferenciaImagen.perfil(otro.getIdUsuario(), otro.getFotoPerfil()), valoracion == null ? null : valoracion.getPuntuacion());
        }).toList();
    }

    private void comprobarIdentidad(Long id, Long usuario) {
        if (!usuario.equals(id))
            throw new AccessDeniedException("No puedes operar en nombre de otro usuario");
    }

    static void comprobarParticipante(Servicios s, Long usuario) {
        if (!usuario.equals(s.getSolicitante().getIdUsuario())
                && !usuario.equals(s.getPublicacion().getUsuario().getIdUsuario()))
            throw new AccessDeniedException("No participas en este servicio");
    }

    public List<ServicioDTO> listarSolicitante(Long id, Long usuario) {
        comprobarIdentidad(id, usuario);
        return repo.findBySolicitante_IdUsuario(usuario).stream().map(this::dto).toList();
    }

    public List<ServicioDTO> listarPropietario(Long id, Long usuario) {
        comprobarIdentidad(id, usuario);
        return repo.findByPublicacion_Usuario_IdUsuario(usuario).stream().map(this::dto).toList();
    }

    public ServicioDTO obtener(Long id, Long usuario) {
        Servicios s = repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Servicio no encontrado"));
        comprobarParticipante(s, usuario);
        return dto(s);
    }

    public ServicioDTO crear(CrearServicioDTO d, Long usuario) {
        comprobarIdentidad(d.idSolicitante(), usuario);
        return solicitar(d.idPublicacion(), usuario).servicio();
    }

    public record Solicitud(ServicioDTO servicio, Long idConversacion) {}

    public Solicitud solicitar(Long publicacion, Long usuario) {
        // El bloqueo de la oferta serializa solicitud y borrado. Chat y acuerdo se guardan juntos.
        Publicaciones p = publicaciones.bloquear(publicacion)
                .orElseThrow(() -> new RecursoNoEncontradoException("Publicación no encontrada"));
        if (p.getEstado() != Publicaciones.Estado.ACTIVA || p.getUsuario().getIdUsuario().equals(usuario))
            throw new ReglaNegocioException("Esta publicación no se puede solicitar");
        var chat = chats.crear(new CrearConversacionDTO(publicacion, usuario), usuario);
        var anterior = ultimo(publicacion, usuario);
        if (anterior != null && ACTIVOS.contains(anterior.estado())) return new Solicitud(anterior, chat.idConversacion());
        Usuarios u = usuarios.getReferenceById(usuario);
        Servicios s = new Servicios();
        s.setPublicacion(p);
        s.setSolicitante(u);
        s.setFechaSolicitud(ahora());
        s.registrarActividad(s.getFechaSolicitud());
        return new Solicitud(dto(repo.save(s)), chat.idConversacion());
    }

    public ServicioDTO ultimo(Long publicacion, Long solicitante) {
        return repo.findFirstByPublicacion_IdPublicacionAndSolicitante_IdUsuarioOrderByIdServicioDesc(publicacion, solicitante)
                .map(this::dto).orElse(null);
    }

    public ServicioDTO acuerdoChat(Long chat, Long usuario) {
        var c = chats.autorizada(chat, usuario);
        return ultimo(c.getPublicacion().getIdPublicacion(), c.getInteresado().getIdUsuario());
    }

    public ServicioDTO cambiarEstado(Long id, Servicios.Estado estado, Long usuario) {
        Servicios s = repo.buscarParaEscritura(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Servicio no encontrado"));
        comprobarParticipante(s, usuario);
        var previo = s.getEstado();
        boolean solicitante = usuario.equals(s.getSolicitante().getIdUsuario());
        if (estado == Servicios.Estado.COMPLETADO && previo == Servicios.Estado.EN_CURSO) {
            if (solicitante ? s.isFinSolicitante() : s.isFinPrestador()) return dto(s);
            s.confirmarFin(solicitante);
            // Solo la segunda persona completa el servicio. Repetir el mismo tick es inocuo.
            if (s.isFinSolicitante() && s.isFinPrestador()) {
                s.setEstado(estado);
                s.setFechaServicio(ahora());
            }
        } else if (estado == Servicios.Estado.ACEPTADO && previo == Servicios.Estado.PENDIENTE && !solicitante) {
            s.setEstado(estado);
        } else if (estado == Servicios.Estado.EN_CURSO && previo == Servicios.Estado.ACEPTADO && solicitante) {
            s.setEstado(estado);
            s.setFechaInicio(ahora());
        } else if ((previo == Servicios.Estado.PENDIENTE || previo == Servicios.Estado.ACEPTADO)
                && (estado == Servicios.Estado.CANCELADO || estado == Servicios.Estado.RECHAZADO && !solicitante)) {
            s.setEstado(estado);
        } else {
            throw new ReglaNegocioException("El estado o el participante no permiten esta acción");
        }
        s.registrarActividad(ahora());
        return dto(s);
    }
}
