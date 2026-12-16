package com.logolling.logolling_api.controller;

import com.logolling.logolling_api.dto.AuthResponseDTO;
import com.logolling.logolling_api.dto.LoginDTO;
import com.logolling.logolling_api.dto.RegistroDTO;
import com.logolling.logolling_api.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    // Constructor: Spring inyecta AuthService
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // REGISTRO
    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> registrar(
            @Valid @RequestBody RegistroDTO datos) {

        AuthResponseDTO respuesta = authService.registrar(datos);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(respuesta);
    }

    // INICIO DE SESIÓN
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(
            @Valid @RequestBody LoginDTO datos) {

        AuthResponseDTO respuesta = authService.login(datos);

        return ResponseEntity.ok(respuesta);
    }
}