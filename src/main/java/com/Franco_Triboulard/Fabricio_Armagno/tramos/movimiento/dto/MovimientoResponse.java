package com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.enums.EstadoSiniestro;

import java.time.LocalDateTime;

public record MovimientoResponse(
        EstadoSiniestro estadoSiniestro,
        LocalDateTime fechaHora,
        String observacion,
        String repuestosFaltantes,
        String autor
) {
}
