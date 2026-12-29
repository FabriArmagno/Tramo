package com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SolicitarAmpliacionRequest(
        @NotNull(message = "El monto de la ampliación es obligatorio")
        @PositiveOrZero(message = "El monto de la ampliación no puede ser negativo")
        @Digits(integer = 12, fraction = 2, message = "El monto de la ampliación no es válido")
        BigDecimal monto,

        // Cuándo se mandó a la compañía; null = hoy
        @PastOrPresent(message = "La fecha de envío no puede ser futura")
        LocalDate enviadoEn,

        // 900 y no 1000: en el movimiento va precedida por "Ampliación solicitada: "
        @Size(max = 900, message = "La observación no puede superar los 900 caracteres")
        String observacion
) {
}
