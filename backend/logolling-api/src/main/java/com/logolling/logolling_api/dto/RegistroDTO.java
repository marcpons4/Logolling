
package com.logolling.logolling_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public record RegistroDTO(

    @NotBlank
    @Size(max = 50)
    String nombre,

    @NotBlank
    @Size(max = 100)
    String apellidos,

    @NotBlank
    @Email
    @Size(max = 254)
    String email,

    @NotBlank
    @Size(min = 8, max = 100)
    @Pattern(regexp = CambioClaveDTO.PATRON, message = CambioClaveDTO.MENSAJE)
    String contrasena

) {}
