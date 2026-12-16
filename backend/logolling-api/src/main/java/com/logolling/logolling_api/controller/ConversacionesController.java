package com.logolling.logolling_api.controller;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.Usuarios;
import com.logolling.logolling_api.service.ConversacionesService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conversaciones")
public class ConversacionesController {
    private final ConversacionesService service;

    public ConversacionesController(ConversacionesService service) {
        this.service = service;
    }

    /** El filtro JWT ya ha comprobado el token y recuperado al usuario de MySQL. */
    @GetMapping
    public List<ConversacionDTO> bandeja(@AuthenticationPrincipal Usuarios usuario) {
        return service.bandeja(usuario.getIdUsuario());
    }

    @GetMapping("/{id}")
    public ConversacionDTO obtener(@PathVariable Long id, @AuthenticationPrincipal Usuarios usuario) {
        return service.obtener(id, usuario.getIdUsuario());
    }

    // Mantenemos la consulta original del equipo para ver solo chats iniciados.
    @GetMapping("/interesado/{idUsuario}")
    public List<ConversacionDTO> listar(@PathVariable Long idUsuario, @AuthenticationPrincipal Usuarios usuario) {
        return service.listarInteresado(idUsuario, usuario.getIdUsuario());
    }

    @PostMapping
    public ResponseEntity<ConversacionDTO> crear(@Valid @RequestBody CrearConversacionDTO datos,
            @AuthenticationPrincipal Usuarios usuario) {
        return ResponseEntity.status(201).body(service.crear(datos, usuario.getIdUsuario()));
    }
}
