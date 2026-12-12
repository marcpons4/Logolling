package com.logolling.logolling_api.service;

import com.logolling.logolling_api.dto.AuthResponseDTO;
import com.logolling.logolling_api.dto.LoginDTO;
import com.logolling.logolling_api.dto.RegistroDTO;
import com.logolling.logolling_api.entity.Usuarios;
import com.logolling.logolling_api.repository.UsuariosRepository;
import com.logolling.logolling_api.security.JwtService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private final UsuariosRepository usuariosRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // Constructor: Spring inyecta las dependencias
    public AuthService(
            UsuariosRepository usuariosRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.usuariosRepository = usuariosRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // REGISTRO
    public AuthResponseDTO registrar(RegistroDTO datos) {

        // Comprobamos si el email ya está registrado
        if (usuariosRepository.existsByEmail(datos.email())) {
            throw new IllegalArgumentException("El email ya está registrado");
        }

        // Ciframos la contraseña antes de guardarla
        String contrasenaHash = passwordEncoder.encode(datos.contrasena());

        // Creamos el usuario
        Usuarios usuario = new Usuarios(
                datos.nombre(),
                datos.apellidos(),
                datos.email(),
                contrasenaHash,
                null,
                null,
                null,
                false,
                true
        );

        // Guardamos el usuario en MySQL
        Usuarios usuarioGuardado = usuariosRepository.save(usuario);

        // Generamos su token JWT
        String token = jwtService.generarToken(usuarioGuardado);

        // Devolvemos los datos de autenticación
        return new AuthResponseDTO(
                token,
                "Bearer",
                usuarioGuardado.getIdUsuario(),
                usuarioGuardado.getNombre(),
                usuarioGuardado.getEmail(),
                usuarioGuardado.isEsAdmin()
        );
    }

    // INICIO DE SESIÓN
    @Transactional(readOnly = true)
    public AuthResponseDTO login(LoginDTO datos) {

        // Buscamos al usuario por su email
        Usuarios usuario = usuariosRepository.findByEmail(datos.email())
                .orElseThrow(() ->
                        new IllegalArgumentException("Credenciales incorrectas"));

        // Comprobamos que el usuario esté activo
        if (!usuario.isActivo()) {
            throw new IllegalArgumentException("La cuenta está desactivada");
        }

        // Comprobamos la contraseña
        if (!passwordEncoder.matches(
                datos.contrasena(),
                usuario.getContrasenaHash())) {

            throw new IllegalArgumentException("Credenciales incorrectas");
        }

        // Generamos el token JWT
        String token = jwtService.generarToken(usuario);

        return new AuthResponseDTO(
                token,
                "Bearer",
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.isEsAdmin()
        );
    }
}