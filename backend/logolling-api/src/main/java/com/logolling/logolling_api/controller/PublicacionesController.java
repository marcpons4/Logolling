package com.logolling.logolling_api.controller;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.Usuarios;
import com.logolling.logolling_api.service.*;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/publicaciones")
public class PublicacionesController {

    private final PublicacionesService service;

    private final CatalogoService catalogo;
    private final DisponibilidadService disponibilidad;

    public PublicacionesController(PublicacionesService service, CatalogoService catalogo,
                                   DisponibilidadService disponibilidad) {
        this.service = service;
        this.catalogo = catalogo;
        this.disponibilidad = disponibilidad;
    }

    private Usuarios obtenerUsuario(Authentication authentication) {
        return (Usuarios) authentication.getPrincipal();
    }

    private boolean esAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    // Android siempre envía página. La consulta autenticada sin parámetros conserva el array de main.
    @GetMapping
    public ResponseEntity<?> listar(@RequestParam(required = false) String texto,
                                    @RequestParam(required = false) Integer categoria,
                                    @RequestParam(required = false) Integer pagina,
                                    @RequestParam(required = false) Integer limite,
                                    Authentication authentication) {
        if (authentication != null && texto == null && categoria == null && pagina == null && limite == null) {
            return ResponseEntity.ok(service.listarVisibles(obtenerUsuario(authentication).getIdUsuario(), esAdmin(authentication)));
        }
        return ResponseEntity.ok(catalogo.buscar(texto, categoria, pagina == null ? 0 : pagina, limite == null ? 20 : limite));
    }

    @GetMapping("/{id}")
    public FichaCatalogo obtener(@PathVariable long id) {
        return catalogo.publicacion(id);
    }

    @GetMapping("/{id}/disponibilidad")
    public FranjaActual disponibilidad(@PathVariable long id) {
        return disponibilidad.actualDePublicacion(id);
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<PublicacionDTO> listarUsuario(@PathVariable Long idUsuario, Authentication authentication) {
        if (!obtenerUsuario(authentication).getIdUsuario().equals(idUsuario) && !esAdmin(authentication)) {
            return service.listarActivasPorUsuario(idUsuario);
        }
        return service.listarPorUsuario(idUsuario);
    }

    @PostMapping
    public ResponseEntity<PublicacionDTO> crear(
            @Valid @RequestBody CrearPublicacionDTO d,
            Authentication authentication) {

        Usuarios usuario = obtenerUsuario(authentication);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.crear(d, usuario.getIdUsuario()));
    }

    @PutMapping("/{id}")
    public PublicacionDTO actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CrearPublicacionDTO d,
            Authentication authentication) {

        Usuarios usuario = obtenerUsuario(authentication);

        return service.actualizar(
                id,
                d,
                usuario.getIdUsuario(),
                esAdmin(authentication)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            Authentication authentication) {

        Usuarios usuario = obtenerUsuario(authentication);

        service.eliminar(
                id,
                usuario.getIdUsuario(),
                esAdmin(authentication)
        );

        return ResponseEntity.noContent().build();
    }
}