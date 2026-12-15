package com.logolling.logolling_api.controller;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.service.ValoracionesService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/valoraciones")
public class ValoracionesController {
    private final ValoracionesService service;

    public ValoracionesController(ValoracionesService s) {
        service = s;
    }

    @GetMapping("/{idServicio}")
    public ValoracionDTO obtener(@PathVariable Long idServicio) {
        return service.obtener(idServicio);
    }

    @PostMapping
    public ResponseEntity<ValoracionDTO> crear(@Valid @RequestBody CrearValoracionDTO d) {
        return ResponseEntity.status(201).body(service.crear(d));
    }
}
