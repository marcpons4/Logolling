package com.logolling.logolling_api.controller;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.service.PublicacionesService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/publicaciones")
public class PublicacionesController {
    private final PublicacionesService service;

    public PublicacionesController(PublicacionesService s) {
        service = s;
    }

    @GetMapping
    public List<PublicacionDTO> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public PublicacionDTO obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<PublicacionDTO> listarUsuario(@PathVariable Long idUsuario) {
        return service.listarPorUsuario(idUsuario);
    }

    @PostMapping
    public ResponseEntity<PublicacionDTO> crear(@Valid @RequestBody CrearPublicacionDTO d) {
        return ResponseEntity.status(201).body(service.crear(d));
    }

    @PutMapping("/{id}")
    public PublicacionDTO actualizar(@PathVariable Long id, @Valid @RequestBody CrearPublicacionDTO d) {
        return service.actualizar(id, d);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
