package com.logolling.logolling_api.controller;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.Usuarios;
import com.logolling.logolling_api.service.MensajesService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/mensajes")
public class MensajesController {
    private final MensajesService service;

    public MensajesController(MensajesService service) {
        this.service = service;
    }

    /** Sin cursores ni límite se conserva el listado completo de la API original. */
    @GetMapping("/conversacion/{idConversacion}")
    public List<MensajeDTO> listar(@PathVariable Long idConversacion, @AuthenticationPrincipal Usuarios usuario,
            @RequestParam(required = false) Long antesDe, @RequestParam(required = false) Long despuesDe,
            @RequestParam(required = false) Integer limite) {
        return service.listarConversacion(idConversacion, usuario.getIdUsuario(), antesDe, despuesDe, limite);
    }

    @PostMapping
    public ResponseEntity<MensajeDTO> crear(@Valid @RequestBody CrearMensajeDTO datos,
            @AuthenticationPrincipal Usuarios usuario) {
        return ResponseEntity.status(201).body(service.crear(datos, usuario.getIdUsuario()));
    }

    @PostMapping(path = "/conversacion/{idConversacion}/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MensajeDTO> subir(@PathVariable Long idConversacion, @RequestPart MultipartFile imagen,
            @AuthenticationPrincipal Usuarios usuario) {
        return ResponseEntity.status(201).body(service.subir(idConversacion, usuario.getIdUsuario(), imagen));
    }

    // Se sirve el adjunto por ID y con JWT, nunca desde un directorio estático público.
    @GetMapping("/{id}/imagen")
    public ResponseEntity<Resource> imagen(@PathVariable Long id, @AuthenticationPrincipal Usuarios usuario) {
        Resource fichero = service.imagen(id, usuario.getIdUsuario());
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .contentType(MediaTypeFactory.getMediaType(fichero).orElseThrow()).body(fichero);
    }

    @PatchMapping("/{id}/leido")
    public ResponseEntity<Void> leido(@PathVariable Long id, @AuthenticationPrincipal Usuarios usuario) {
        service.marcarLeido(id, usuario.getIdUsuario());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/conversacion/{idConversacion}/leidos")
    public ResponseEntity<Void> leidos(@PathVariable Long idConversacion, @RequestParam Long hasta,
            @AuthenticationPrincipal Usuarios usuario) {
        service.marcarRecibidos(idConversacion, usuario.getIdUsuario(), hasta);
        return ResponseEntity.noContent().build();
    }
}
