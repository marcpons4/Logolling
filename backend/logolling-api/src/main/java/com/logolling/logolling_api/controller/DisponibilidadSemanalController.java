package com.logolling.logolling_api.controller;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.service.DisponibilidadSemanalService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/disponibilidad")
public class DisponibilidadSemanalController {
    private final DisponibilidadSemanalService service;

    public DisponibilidadSemanalController(DisponibilidadSemanalService s) {
        service = s;
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<DisponibilidadDTO> listar(@PathVariable Long idUsuario) {
        return service.listarUsuario(idUsuario);
    }

    @PostMapping
    public ResponseEntity<DisponibilidadDTO> crear(@Valid @RequestBody CrearDisponibilidadDTO d) {
        return ResponseEntity.status(201).body(service.crear(d));
    }

    @DeleteMapping
    public ResponseEntity<Void> eliminar(@RequestParam Long idUsuario, @RequestParam Byte diaSemana,
            @RequestParam java.time.LocalTime hora) {
        service.eliminar(idUsuario, diaSemana, hora);
        return ResponseEntity.noContent().build();
    }
}
