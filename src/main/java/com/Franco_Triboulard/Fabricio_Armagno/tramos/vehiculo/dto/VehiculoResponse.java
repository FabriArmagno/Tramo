package com.Franco_Triboulard.Fabricio_Armagno.tramos.vehiculo.dto;

public record VehiculoResponse(
        Long id,
        String patente,
        String marca,
        String modelo,
        Integer anio) {
}
