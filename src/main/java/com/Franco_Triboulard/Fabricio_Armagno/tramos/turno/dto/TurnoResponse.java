package com.Franco_Triboulard.Fabricio_Armagno.tramos.turno.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.turno.enums.TipoTurno;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.vehiculo.dto.VehiculoResponse;

import java.time.LocalDate;
import java.time.LocalTime;

public record TurnoResponse(
        Long id,
        LocalDate fecha,
        LocalTime hora,
        TipoTurno tipoTurno,
        Long siniestroId,
        VehiculoResponse vehiculoResponse,
        String nombreAsegurado
) {
}
