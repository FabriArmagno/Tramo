package com.Franco_Triboulard.Fabricio_Armagno.tramos.trabajoAparte.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record NuevoTrabajoAparteRequest(
        @NotBlank(message = "La descripción del trabajo es obligatoria")
        @Size(max = 200, message = "La descripción no puede superar los 200 caracteres")
        String descripcion,

        // Opcional: puede no estar definido todavía
        @PositiveOrZero(message = "El monto no puede ser negativo")
        @Digits(integer = 12, fraction = 2, message = "El monto no es válido")
        BigDecimal monto
) {
}
