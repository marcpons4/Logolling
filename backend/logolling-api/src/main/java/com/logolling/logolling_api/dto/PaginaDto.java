package com.logolling.logolling_api.dto;

import java.util.List;

public record PaginaDto<T>(List<T> elementos, int pagina, boolean haySiguiente) {}
