package com.logolling.logolling_api.controller;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.Usuarios;
import com.logolling.logolling_api.service.*;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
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
                                    @RequestParam(required = false) List<Integer> categoria,
                                    @RequestParam(required = false) Long semilla,
                                    @RequestParam(required = false) Integer pagina,
                                    @RequestParam(required = false) Integer limite,
                                    Authentication authentication) {
        if (authentication != null && texto == null && categoria == null && pagina == null && limite == null && semilla == null) {
            return ResponseEntity.ok(service.listarVisibles(obtenerUsuario(authentication).getIdUsuario(), esAdmin(authentication)));
        }
        Long usuario = authentication == null ? null : obtenerUsuario(authentication).getIdUsuario();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(catalogo.buscar(texto, categoria == null ? List.of() : categoria, usuario,
                        semilla == null ? 0 : semilla, pagina == null ? 0 : pagina, limite == null ? 20 : limite));
    }

    @GetMapping("/{id}")
    public FichaCatalogo obtener(@PathVariable long id) {
        return catalogo.publicacion(id);
    }

    @GetMapping("/{id}/disponibilidad")
    public ResponseEntity<FranjaActual> disponibilidad(@PathVariable long id) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(disponibilidad.actualDePublicacion(id));
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<PublicacionDTO> listarUsuario(@PathVariable Long idUsuario, Authentication authentication) {
        if (!obtenerUsuario(authentication).getIdUsuario().equals(idUsuario) && !esAdmin(authentication)) {
            return service.listarActivasPorUsuario(idUsuario);
        }
        return service.listarPorUsuario(idUsuario);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PublicacionDTO> crear(
            @Valid @RequestBody CrearPublicacionDTO d,
            Authentication authentication) {

        Usuarios usuario = obtenerUsuario(authentication);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.crear(d, usuario.getIdUsuario(), null, null));
    }

    // Los datos y la imagen se confirman juntos: una subida fallida no crea una publicación.
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PublicacionDTO> crearConImagen(@Valid @RequestPart CrearPublicacionDTO datos,
            @RequestPart(required = false) MultipartFile imagen,
            @RequestHeader(name = "Idempotency-Key", required = false) UUID intento, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.crear(datos, obtenerUsuario(auth).getIdUsuario(), imagen, intento));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public PublicacionDTO actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CrearPublicacionDTO d,
            Authentication authentication) {

        Usuarios usuario = obtenerUsuario(authentication);

        return service.actualizar(
                id,
                d,
                usuario.getIdUsuario(),
                esAdmin(authentication), null, false
        );
    }

    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PublicacionDTO actualizarConImagen(@PathVariable Long id, @Valid @RequestPart CrearPublicacionDTO datos,
            @RequestPart(required = false) MultipartFile imagen,
            @RequestParam(defaultValue = "false") boolean quitarImagen, Authentication auth) {
        return service.actualizar(id, datos, obtenerUsuario(auth).getIdUsuario(), esAdmin(auth), imagen, quitarImagen);
    }

    @GetMapping("/{id}/imagen/{nombre}")
    public ResponseEntity<Resource> imagen(@PathVariable Long id, @PathVariable String nombre, Authentication auth) {
        return RespuestaImagen.descargar(service.imagen(id, obtenerUsuario(auth).getIdUsuario(), nombre));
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