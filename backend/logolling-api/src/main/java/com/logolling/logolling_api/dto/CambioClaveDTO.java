package com.logolling.logolling_api.dto;

import jakarta.validation.constraints.*;

public record CambioClaveDTO(@NotBlank String actual,
        @NotBlank @Size(min = 8, max = 100) @Pattern(regexp = CambioClaveDTO.PATRON, message = CambioClaveDTO.MENSAJE)
        String nueva) {
    // Solo se aplica a contraseñas nuevas. El login sigue comprobando el hash existente.
    public static final String PATRON = "(?s)(?=.*\\p{Lu})(?=.*\\p{Nd})(?=.*[\\p{P}\\p{S}]).*";
    public static final String MENSAJE = "Debe incluir una mayúscula, un número y un carácter especial";
}
