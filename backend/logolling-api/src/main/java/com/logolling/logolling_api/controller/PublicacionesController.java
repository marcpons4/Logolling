package com.logolling.logolling_api.controller;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.entity.Usuarios;
import com.logolling.logolling_api.service.PublicacionesService;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/publicaciones")
public class PublicacionesController {

    private final PublicacionesService service;

    public PublicacionesController(PublicacionesService s) {
        service = s;
    }

    private Usuarios obtenerUsuario(Authentication authentication) {
        return (Usuarios) authentication.getPrincipal();
    }

    private boolean esAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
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
    public ResponseEntity<PublicacionDTO> crear(
            @Valid @RequestBody CrearPublicacionDTO d,
            Authentication authentication) {

        Usuarios usuario = obtenerUsuario(authentication);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.crear(d, usuario.getIdUsuario()));
    }

    @PutMapping("/{id}")
    public PublicacionDTO actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CrearPublicacionDTO d,
            Authentication authentication) {

        Usuarios usuario = obtenerUsuario(authentication);

        return service.actualizar(
                id,
                d,
                usuario.getIdUsuario(),
                esAdmin(authentication)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            Authentication authentication) {

        Usuarios usuario = obtenerUsuario(authentication);

        service.eliminar(
                id,
                usuario.getIdUsuario(),
                esAdmin(authentication)
        );

        return ResponseEntity.noContent().build();
    }
}