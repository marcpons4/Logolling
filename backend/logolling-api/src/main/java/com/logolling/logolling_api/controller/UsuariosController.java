package com.logolling.logolling_api.controller;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.Usuarios;
import com.logolling.logolling_api.service.UsuariosService;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuariosController {

    private final UsuariosService service;

    public UsuariosController(UsuariosService s) {
        service = s;
    }

    // Comprueba si el usuario autenticado es administrador
    private boolean esAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    // Comprueba si el usuario puede modificar la cuenta indicada
    private void comprobarPermiso(Long id, Authentication authentication) {

        Usuarios usuario = (Usuarios) authentication.getPrincipal();

        if (!usuario.getIdUsuario().equals(id) && !esAdmin(authentication)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No tienes permiso para realizar esta operación"
            );
        }
    }

    // LISTAR TODOS LOS USUARIOS
    // Solo los administradores podrán acceder
    @GetMapping
    public List<UsuarioDTO> listar() {
        return service.listar();
    }

    // OBTENER EL PROPIO PERFIL
    @GetMapping("/me")
    public UsuarioDTO obtenerMiPerfil(Authentication authentication) {

        Usuarios usuario = (Usuarios) authentication.getPrincipal();

        return service.obtener(usuario.getIdUsuario());
    }

    // OBTENER UN USUARIO POR ID
    @GetMapping("/{id}")
    public UsuarioDTO obtener(@PathVariable Long id, Authentication authentication) {
        comprobarPermiso(id, authentication);
        return service.obtener(id);
    }

    // ACTUALIZAR UN USUARIO
    @PutMapping("/{id}")
    public UsuarioDTO actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CrearUsuarioDTO d,
            Authentication authentication) {

        comprobarPermiso(id, authentication);

        return service.actualizar(id, d);
    }

    @GetMapping("/{id}/perfil")
    public ResponseEntity<PerfilPublicoDTO> perfil(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(service.perfil(id, ((Usuarios) auth.getPrincipal()).getIdUsuario()));
    }

    @PatchMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void editar(@Valid @RequestBody EditarPerfilDTO datos, Authentication auth) {
        service.editar(((Usuarios)auth.getPrincipal()).getIdUsuario(), datos, null, false);
    }

    @PutMapping(path = "/me/perfil", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UsuarioDTO editarPerfil(@Valid @RequestPart EditarPerfilDTO datos,
            @RequestPart(required = false) MultipartFile imagen,
            @RequestParam(defaultValue = "false") boolean quitarFoto, Authentication auth) {
        return service.editar(((Usuarios) auth.getPrincipal()).getIdUsuario(), datos, imagen, quitarFoto);
    }

    @GetMapping("/{id}/foto/{nombre}")
    public ResponseEntity<Resource> foto(@PathVariable Long id, @PathVariable String nombre) {
        return RespuestaImagen.descargar(service.foto(id, nombre));
    }

    @PutMapping("/me/clave")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clave(@Valid @RequestBody CambioClaveDTO datos, Authentication auth) {
        service.cambiarClave(((Usuarios)auth.getPrincipal()).getIdUsuario(), datos);
    }

    // ELIMINAR UN USUARIO
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            Authentication authentication) {

        comprobarPermiso(id, authentication);

        service.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}