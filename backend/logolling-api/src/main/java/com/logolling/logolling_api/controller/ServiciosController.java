package com.logolling.logolling_api.controller;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.Servicios;
import com.logolling.logolling_api.service.ServiciosService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/servicios")
public class ServiciosController {
    private final ServiciosService service;

    public ServiciosController(ServiciosService s) {
        service = s;
    }

    @GetMapping("/{id}")
    public ServicioDTO obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @GetMapping("/solicitante/{idUsuario}")
    public List<ServicioDTO> listarSolicitante(@PathVariable Long idUsuario) {
        return service.listarSolicitante(idUsuario);
    }

    @GetMapping("/propietario/{idUsuario}")
    public List<ServicioDTO> listarPropietario(@PathVariable Long idUsuario) {
        return service.listarPropietario(idUsuario);
    }

    @PostMapping
    public ResponseEntity<ServicioDTO> crear(@Valid @RequestBody CrearServicioDTO d) {
        return ResponseEntity.status(201).body(service.crear(d));
    }

    @PatchMapping("/{id}/estado")
    public ServicioDTO estado(@PathVariable Long id, @RequestParam Servicios.Estado estado) {
        return service.cambiarEstado(id, estado);
    }
}
