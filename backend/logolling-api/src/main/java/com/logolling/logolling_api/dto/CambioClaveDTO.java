package com.logolling.logolling_api.dto;

import jakarta.validation.constraints.*;

public record CambioClaveDTO(@NotBlank String actual, @NotBlank @Size(min=8,max=100) String nueva) {}
