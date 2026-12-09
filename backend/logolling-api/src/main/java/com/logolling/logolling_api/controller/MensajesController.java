package com.logolling.logolling_api.controller;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.service.MensajesService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/mensajes")
public class MensajesController {
    private final MensajesService service;

    public MensajesController(MensajesService s) {
        service = s;
    }

    @GetMapping("/conversacion/{idConversacion}")
    public List<MensajeDTO> listar(@PathVariable Long idConversacion) {
        return service.listarConversacion(idConversacion);
    }

    @PostMapping
    public ResponseEntity<MensajeDTO> crear(@Valid @RequestBody CrearMensajeDTO d) {
        return ResponseEntity.status(201).body(service.crear(d));
    }

    @PatchMapping("/{id}/leido")
    public ResponseEntity<Void> leido(@PathVariable Long id) {
        service.marcarLeido(id);
        return ResponseEntity.noContent().build();
    }
}
