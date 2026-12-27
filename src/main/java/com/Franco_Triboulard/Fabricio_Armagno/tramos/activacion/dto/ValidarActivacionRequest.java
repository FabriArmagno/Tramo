package com.Franco_Triboulard.Fabricio_Armagno.tramos.activacion.dto;

import jakarta.validation.constraints.NotBlank;

public record ValidarActivacionRequest(
        @NotBlank(message = "El token es obligatorio") String token
) {
}
