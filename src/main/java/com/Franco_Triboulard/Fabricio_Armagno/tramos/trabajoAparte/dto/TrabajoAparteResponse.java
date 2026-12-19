package com.Franco_Triboulard.Fabricio_Armagno.tramos.trabajoAparte.dto;

import java.math.BigDecimal;

public record TrabajoAparteResponse(
        Long id,
        String descripcion,
        BigDecimal monto
) {
}
