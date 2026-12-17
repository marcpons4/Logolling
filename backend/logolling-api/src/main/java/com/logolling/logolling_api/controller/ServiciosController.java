package com.logolling.logolling_api.controller;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.Servicios;
import com.logolling.logolling_api.entity.Usuarios;
import com.logolling.logolling_api.service.ServiciosService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/servicios")
public class ServiciosController {
    private final ServiciosService service;

    public ServiciosController(ServiciosService s) {
        service = s;
    }

    /** El filtro JWT ya ha comprobado la identidad del usuario de la petición. */
    @GetMapping("/historial")
    public List<HistorialDTO> historial(@AuthenticationPrincipal Usuarios usuario) {
        return service.historial(usuario.getIdUsuario());
    }

    @GetMapping("/{id}")
    public ServicioDTO obtener(@PathVariable Long id, @AuthenticationPrincipal Usuarios usuario) {
        return service.obtener(id, usuario.getIdUsuario());
    }

    @GetMapping("/solicitante/{idUsuario}")
    public List<ServicioDTO> listarSolicitante(@PathVariable Long idUsuario, @AuthenticationPrincipal Usuarios usuario) {
        return service.listarSolicitante(idUsuario, usuario.getIdUsuario());
    }

    @GetMapping("/propietario/{idUsuario}")
    public List<ServicioDTO> listarPropietario(@PathVariable Long idUsuario, @AuthenticationPrincipal Usuarios usuario) {
        return service.listarPropietario(idUsuario, usuario.getIdUsuario());
    }

    @PostMapping("/solicitar/{publicacion}")
    public ServiciosService.Solicitud solicitar(@PathVariable Long publicacion, @AuthenticationPrincipal Usuarios usuario) {
        return service.solicitar(publicacion, usuario.getIdUsuario());
    }

    @GetMapping("/conversacion/{chat}")
    public ResponseEntity<ServicioDTO> acuerdo(@PathVariable Long chat, @AuthenticationPrincipal Usuarios usuario) {
        return ResponseEntity.ofNullable(service.acuerdoChat(chat, usuario.getIdUsuario()));
    }

    @GetMapping("/publicacion/{id}/ultimo")
    public ResponseEntity<ServicioDTO> ultimo(@PathVariable Long id, @AuthenticationPrincipal Usuarios usuario) {
        return ResponseEntity.ofNullable(service.ultimo(id, usuario.getIdUsuario()));
    }

    @PostMapping
    public ResponseEntity<ServicioDTO> crear(@Valid @RequestBody CrearServicioDTO d,
                                             @AuthenticationPrincipal Usuarios usuario) {
        return ResponseEntity.status(201).body(service.crear(d, usuario.getIdUsuario()));
    }

    @PatchMapping("/{id}/estado")
    public ServicioDTO estado(@PathVariable Long id, @RequestParam Servicios.Estado estado,
                              @AuthenticationPrincipal Usuarios usuario) {
        return service.cambiarEstado(id, estado, usuario.getIdUsuario());
    }
}
