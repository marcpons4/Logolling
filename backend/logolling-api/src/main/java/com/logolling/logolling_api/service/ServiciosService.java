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
    private final Clock reloj;

    public ServiciosService(ServiciosRepository r, PublicacionesRepository p, UsuariosRepository u, Clock reloj) {
        repo = r;
        publicaciones = p;
        usuarios = u;
        this.reloj = reloj;
    }

    private ServicioDTO dto(Servicios s) {
        return new ServicioDTO(s.getIdServicio(), s.getPublicacion().getIdPublicacion(),
                s.getSolicitante().getIdUsuario(), s.getEstado(), s.getFechaServicio());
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
                    p.getTipoServicio().getNombre(), s.getFechaServicio(), otro.getNombre(), otro.getApellidos(),
                    otro.getFotoPerfil(), valoracion == null ? null : valoracion.getPuntuacion());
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
        Publicaciones p = publicaciones.findById(d.idPublicacion())
                .orElseThrow(() -> new RecursoNoEncontradoException("Publicación no encontrada"));
        Usuarios u = usuarios.findById(usuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        if (p.getUsuario().getIdUsuario().equals(u.getIdUsuario()))
            throw new ReglaNegocioException("No puedes solicitar tu propia publicación");
        if (p.getEstado() != Publicaciones.Estado.ACTIVA)
            throw new ReglaNegocioException("La publicación no está activa");
        Servicios s = new Servicios();
        s.setPublicacion(p);
        s.setSolicitante(u);
        s.setFechaServicio(d.fechaServicio());
        return dto(repo.save(s));
    }

    public ServicioDTO cambiarEstado(Long id, Servicios.Estado estado, Long usuario) {
        Servicios s = repo.buscarParaEscritura(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Servicio no encontrado"));
        comprobarParticipante(s, usuario);
        // El solicitante puede cancelar, pero no marcar su petición como completada para valorarla.
        if (estado != Servicios.Estado.CANCELADO)
            comprobarIdentidad(s.getPublicacion().getUsuario().getIdUsuario(), usuario);
        if (s.getEstado() == Servicios.Estado.COMPLETADO)
            throw new ReglaNegocioException("Un servicio completado se conserva en el historial");
        if (estado == Servicios.Estado.COMPLETADO && s.getFechaServicio() == null)
            s.setFechaServicio(LocalDateTime.now(reloj));
        s.setEstado(estado);
        return dto(repo.save(s));
    }
}
