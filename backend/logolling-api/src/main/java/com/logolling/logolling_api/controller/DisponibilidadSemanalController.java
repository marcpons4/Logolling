package com.logolling.logolling_api.controller;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.service.DisponibilidadSemanalService;
import jakarta.validation.Valid;
import com.logolling.logolling_api.entity.Usuarios;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.AccessDeniedException;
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

    private void comprobarTitular(Long id, Usuarios usuario) {
        if (!usuario.getIdUsuario().equals(id)) throw new AccessDeniedException("Calendario de otro usuario");
    }

    @PutMapping
    public DisponibilidadDTO guardar(@Valid @RequestBody CrearDisponibilidadDTO d, @AuthenticationPrincipal Usuarios usuario) {
        comprobarTitular(d.idUsuario(), usuario);
        return service.guardar(d);
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<DisponibilidadDTO> listar(@PathVariable Long idUsuario, @AuthenticationPrincipal Usuarios usuario) {
        comprobarTitular(idUsuario, usuario);
        return service.listarUsuario(idUsuario);
    }

    public record Semana(@jakarta.validation.constraints.NotNull @jakarta.validation.constraints.Size(max=168)
            List<@jakarta.validation.constraints.NotNull @Valid CrearDisponibilidadDTO> cambios) {}

    @PutMapping("/semana")
    public List<DisponibilidadDTO> semana(@Valid @RequestBody Semana semana, @AuthenticationPrincipal Usuarios usuario) {
        return service.guardarSemana(usuario.getIdUsuario(), semana.cambios());
    }

    @PostMapping
    public ResponseEntity<DisponibilidadDTO> crear(@Valid @RequestBody CrearDisponibilidadDTO d, @AuthenticationPrincipal Usuarios usuario) {
        comprobarTitular(d.idUsuario(), usuario);
        return ResponseEntity.status(201).body(service.crear(d));
    }

    @DeleteMapping
    public ResponseEntity<Void> eliminar(@RequestParam Long idUsuario, @RequestParam Byte diaSemana,
            @RequestParam java.time.LocalTime hora, @AuthenticationPrincipal Usuarios usuario) {
        comprobarTitular(idUsuario, usuario);
        service.eliminar(idUsuario, diaSemana, hora);
        return ResponseEntity.noContent().build();
    }
}
