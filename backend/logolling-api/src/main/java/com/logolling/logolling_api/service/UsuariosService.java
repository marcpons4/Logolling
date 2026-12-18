package com.logolling.logolling_api.service;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.Usuarios;
import com.logolling.logolling_api.exception.*;
import com.logolling.logolling_api.repository.*;
import com.logolling.logolling_api.entity.Publicaciones;
import org.springframework.stereotype.Service;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
@Transactional
public class UsuariosService {
    private final UsuariosRepository repo;
    private final PasswordEncoder encoder;

    private final PublicacionesRepository publicaciones;
    private final ValoracionesRepository notas;
    private final DisponibilidadSemanalService agenda;
    private final DisponibilidadService disponibilidad;
    private final ImagenesCatalogo imagenes;

    public UsuariosService(UsuariosRepository repo, PasswordEncoder encoder, PublicacionesRepository publicaciones,
            ValoracionesRepository notas, DisponibilidadSemanalService agenda, DisponibilidadService disponibilidad, ImagenesCatalogo imagenes) {
        this.publicaciones = publicaciones;
        this.notas = notas;
        this.agenda = agenda;
        this.disponibilidad = disponibilidad;
        this.imagenes = imagenes;
        this.repo = repo;
        this.encoder = encoder;
    }

    private UsuarioDTO dto(Usuarios u) {
        return new UsuarioDTO(u.getIdUsuario(), u.getNombre(), u.getApellidos(), u.getEmail(), ReferenciaImagen.perfil(u.getIdUsuario(), u.getFotoPerfil()),
                u.getDescripcion(), u.getTelefono(), u.isEsAdmin(), u.isActivo());
    }

    public List<UsuarioDTO> listar() {
        return repo.findAll().stream().map(this::dto).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioDTO obtener(Long id) {
        return dto(repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado")));
    }

    @Transactional(readOnly = true)
    public PerfilPublicoDTO perfil(Long id, Long visitante) {
        var u = repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        var resumen = notas.resumen(id);
        var fichas = publicaciones.findByUsuario_IdUsuario(id).stream()
                .filter(p -> p.getEstado() == Publicaciones.Estado.ACTIVA ||
                        id.equals(visitante) && p.getEstado() != Publicaciones.Estado.ELIMINADA)
                .map(FichaCatalogo::desde).toList();
        return new PerfilPublicoDTO(id,u.getNombre(),u.getApellidos(),u.getDescripcion(), ReferenciaImagen.perfil(id, u.getFotoPerfil()),
                resumen.getMedia(),resumen.getTotal(),agenda.listarUsuario(id),fichas,
                disponibilidad.actualDeUsuario(id));
    }

    public UsuarioDTO editar(Long id, EditarPerfilDTO datos, MultipartFile foto, boolean quitarFoto) {
        var u = repo.bloquear(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        u.setFotoPerfil(imagenes.perfiles.cambiar(u.getFotoPerfil(), foto, quitarFoto));
        u.setNombre(datos.nombre().strip());
        u.setApellidos(datos.apellidos().strip());
        u.setDescripcion(datos.descripcion());
        if (datos.telefono() != null) u.setTelefono(datos.telefono());
        return dto(u);
    }

    @Transactional(readOnly = true)
    public Resource foto(Long id, String nombre) {
        var u = repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        if (!nombre.equals(u.getFotoPerfil())) throw new RecursoNoEncontradoException("Imagen no encontrada");
        return imagenes.perfiles.abrir(nombre);
    }

    public void cambiarClave(Long id, CambioClaveDTO datos) {
        var u = repo.getReferenceById(id);
        if (!encoder.matches(datos.actual(),u.getContrasenaHash()))
            throw new ReglaNegocioException("Contraseña actual incorrecta");
        u.setContrasenaHash(encoder.encode(datos.nueva()));
    }

    public UsuarioDTO crear(CrearUsuarioDTO d) {
        if (!d.contrasena().matches(CambioClaveDTO.PATRON)) {
            throw new ErrorApi(org.springframework.http.HttpStatus.BAD_REQUEST, CambioClaveDTO.MENSAJE);
        }
        if (repo.existsByEmail(d.email()))
            throw new ReglaNegocioException("El email ya está registrado");
        Usuarios u = new Usuarios(d.nombre(), d.apellidos(), d.email(), encoder.encode(d.contrasena()), null,
                d.descripcion(), d.telefono(), false, true);
        return dto(repo.save(u));
    }

    public UsuarioDTO actualizar(Long id, CrearUsuarioDTO d) {
        Usuarios u = repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        repo.findByEmail(d.email()).filter(x -> !x.getIdUsuario().equals(id)).ifPresent(x -> {
            throw new ReglaNegocioException("El email ya está registrado");
        });
        u.setNombre(d.nombre());
        u.setApellidos(d.apellidos());
        u.setEmail(d.email());
        // La contraseña se modifica exclusivamente mediante el endpoint que comprueba la actual.
        u.setDescripcion(d.descripcion());
        u.setTelefono(d.telefono());
        return dto(repo.save(u));
    }

    public void eliminar(Long id) {
        if (!repo.existsById(id))
            throw new RecursoNoEncontradoException("Usuario no encontrado");
        repo.deleteById(id);
    }
}
