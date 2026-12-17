package com.logolling.logolling_api.controller;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.Usuarios;
import com.logolling.logolling_api.service.ValoracionesService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/valoraciones")
public class ValoracionesController {
    private final ValoracionesService service;

    public ValoracionesController(ValoracionesService s) {
        service = s;
    }

    @GetMapping("/{idServicio}")
    public ValoracionDTO obtener(@PathVariable Long idServicio, @AuthenticationPrincipal Usuarios usuario) {
        return service.obtener(idServicio, usuario.getIdUsuario());
    }

    @PostMapping
    public ResponseEntity<ValoracionDTO> crear(@Valid @RequestBody CrearValoracionDTO d,
                                              @AuthenticationPrincipal Usuarios usuario) {
        return ResponseEntity.status(201).body(service.crear(d, usuario.getIdUsuario()));
    }
}
