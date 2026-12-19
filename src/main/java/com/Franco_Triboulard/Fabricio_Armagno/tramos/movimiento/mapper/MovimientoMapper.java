package com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento.mapper;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento.Movimiento;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento.dto.MovimientoResponse;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class MovimientoMapper {
    public MovimientoResponse toResponse(Movimiento movimiento) {
        return new MovimientoResponse(
                movimiento.getEstado(),
                movimiento.getFechaHora(),
                movimiento.getObservacion()
        );
    }

    public List<MovimientoResponse> toResponseList(List<Movimiento> movimientos) {
        return movimientos.stream()
                .sorted(Comparator.comparing(Movimiento::getFechaHora).reversed())
                .map(this::toResponse)
                .toList();
    }
}
