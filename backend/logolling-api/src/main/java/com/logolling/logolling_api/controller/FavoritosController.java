package com.logolling.logolling_api.controller;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.service.FavoritosService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/favoritos")
public class FavoritosController {
    private final FavoritosService service;

    public FavoritosController(FavoritosService s) {
        service = s;
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<FavoritoDTO> listar(@PathVariable Long idUsuario) {
        return service.listarUsuario(idUsuario);
    }

    @PostMapping
    public ResponseEntity<FavoritoDTO> crear(@RequestParam Long idUsuario, @RequestParam Long idPublicacion) {
        return ResponseEntity.status(201).body(service.crear(idUsuario, idPublicacion));
    }

    @DeleteMapping
    public ResponseEntity<Void> eliminar(@RequestParam Long idUsuario, @RequestParam Long idPublicacion) {
        service.eliminar(idUsuario, idPublicacion);
        return ResponseEntity.noContent().build();
    }
}
