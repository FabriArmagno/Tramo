package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.enums.EstadoSiniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.vehiculo.dto.VehiculoResponse;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record SiniestroProductorResponse(
        Long id,
        String numeroSiniestro,
        String compania,
        LocalDate fechaSiniestro,
        String asegurado,
        String telefonoAsegurado,
        String daniosDeclarados,
        String nroPoliza,
        EstadoSiniestro estadoActual,
        boolean fueraDelTaller,
        LocalDateTime fechaCreacion,
        VehiculoResponse vehiculo
) {
}
