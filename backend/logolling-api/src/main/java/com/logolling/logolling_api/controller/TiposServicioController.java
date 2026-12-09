package com.logolling.logolling_api.controller;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.service.TiposServicioService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/tipos-servicio")
public class TiposServicioController {
    private final TiposServicioService service;

    public TiposServicioController(TiposServicioService s) {
        service = s;
    }

    @GetMapping
    public List<TipoServicioDTO> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public TipoServicioDTO obtener(@PathVariable Integer id) {
        return service.obtener(id);
    }

    @PostMapping
    public ResponseEntity<TipoServicioDTO> crear(@RequestParam String nombre, @RequestParam String icono) {
        return ResponseEntity.status(201).body(service.crear(nombre, icono));
    }

    @PutMapping("/{id}")
    public TipoServicioDTO actualizar(@PathVariable Integer id, @RequestParam String nombre,
            @RequestParam String icono) {
        return service.actualizar(id, nombre, icono);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
