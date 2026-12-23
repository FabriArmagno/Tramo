package com.Franco_Triboulard.Fabricio_Armagno.tramos.turno.mapper;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.turno.Turno;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.turno.dto.TurnoResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.vehiculo.mapper.VehiculoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TurnoMapper {
    private final VehiculoMapper vehiculoMapper;

    public TurnoResponse toResponse(Turno t){
        return new TurnoResponse(
                t.getId(),
                t.getFecha(),
                t.getHora(),
                t.getTipoTurno(),
                t.getSiniestro().getId(),
                vehiculoMapper.toResponse(t.getSiniestro().getVehiculo()),
                t.getSiniestro().getAseguradoNombre()
        );
    }

    public List<TurnoResponse>toResponseList(List<Turno> turnos){
        return turnos.stream()
                .map(this::toResponse)
                .toList();
    }
}
