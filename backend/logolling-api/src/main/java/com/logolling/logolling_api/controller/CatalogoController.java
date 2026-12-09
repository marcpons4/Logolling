package com.logolling.logolling_api.controller;

import com.logolling.logolling_api.dto.*;
import com.logolling.logolling_api.service.CatalogoService;
import com.logolling.logolling_api.service.DisponibilidadService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogoController {
    private final CatalogoService catalogo;
    private final DisponibilidadService disponibilidad;

    public CatalogoController(CatalogoService catalogo, DisponibilidadService disponibilidad) {
        this.catalogo = catalogo;
        this.disponibilidad = disponibilidad;
    }

    @GetMapping("/tipos-servicio")
    public List<TipoServicioDto> categorias() {
        return catalogo.categorias();
    }

    @GetMapping("/publicaciones")
    public PaginaDto<PublicacionDto> buscar(@RequestParam(required = false) String texto,
                                           @RequestParam(required = false) Integer categoria,
                                           @RequestParam(defaultValue = "0") int pagina,
                                           @RequestParam(defaultValue = "20") int limite) {
        return catalogo.buscar(texto, categoria, pagina, limite);
    }

    @GetMapping("/publicaciones/{id}")
    public PublicacionDto publicacion(@PathVariable long id) {
        return catalogo.publicacion(id);
    }

    @GetMapping("/publicaciones/{id}/disponibilidad")
    public DisponibilidadDto disponibilidad(@PathVariable long id) {
        return disponibilidad.actualDePublicacion(id);
    }
}
