package com.Franco_Triboulard.Fabricio_Armagno.tramos.vehiculo.mapper;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.vehiculo.Vehiculo;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.vehiculo.dto.VehiculoResponse;
import org.springframework.stereotype.Component;

@Component
public class VehiculoMapper {

    public VehiculoResponse toResponse(Vehiculo v) {
        if (v == null) {
            return null;
        }
        return new VehiculoResponse(v.getId(), v.getPatente(), v.getMarca(), v.getModelo(), v.getAnio());
    }
}
