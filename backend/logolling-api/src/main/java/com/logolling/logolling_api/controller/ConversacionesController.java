package com.logolling.logolling_api.controller;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.service.ConversacionesService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/conversaciones")
public class ConversacionesController {
    private final ConversacionesService service;

    public ConversacionesController(ConversacionesService s) {
        service = s;
    }

    @GetMapping("/{id}")
    public ConversacionDTO obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @GetMapping("/interesado/{idUsuario}")
    public List<ConversacionDTO> listar(@PathVariable Long idUsuario) {
        return service.listarInteresado(idUsuario);
    }

    @PostMapping
    public ResponseEntity<ConversacionDTO> crear(@Valid @RequestBody CrearConversacionDTO d) {
        return ResponseEntity.status(201).body(service.crear(d));
    }
}
