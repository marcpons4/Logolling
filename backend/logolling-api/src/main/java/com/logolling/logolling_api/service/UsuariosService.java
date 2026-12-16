package com.logolling.logolling_api.service;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.Usuarios;
import com.logolling.logolling_api.exception.*;
import com.logolling.logolling_api.repository.UsuariosRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
@Transactional
    public class UsuariosService {
    private final UsuariosRepository repo;
    private final PasswordEncoder encoder;

    public UsuariosService(UsuariosRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    private UsuarioDTO dto(Usuarios u) {
        return new UsuarioDTO(u.getIdUsuario(), u.getNombre(), u.getApellidos(), u.getEmail(), u.getFotoPerfil(),
                u.getDescripcion(), u.getTelefono(), u.isEsAdmin(), u.isActivo());
    }

    public List<UsuarioDTO> listar() {
        return repo.findAll().stream().map(this::dto).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioDTO obtener(Long id) {
        return dto(repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado")));
    }

    public UsuarioDTO crear(CrearUsuarioDTO d) {
        if (repo.existsByEmail(d.email()))
            throw new ReglaNegocioException("El email ya está registrado");
        Usuarios u = new Usuarios(d.nombre(), d.apellidos(), d.email(), encoder.encode(d.contrasena()), d.fotoPerfil(),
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
        u.setContrasenaHash(encoder.encode(d.contrasena()));
        u.setFotoPerfil(d.fotoPerfil());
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
