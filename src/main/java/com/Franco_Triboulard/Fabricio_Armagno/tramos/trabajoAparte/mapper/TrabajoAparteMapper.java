package com.Franco_Triboulard.Fabricio_Armagno.tramos.trabajoAparte.mapper;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.trabajoAparte.TrabajoAparte;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.trabajoAparte.dto.TrabajoAparteResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TrabajoAparteMapper {
    public TrabajoAparteResponse toResponse(TrabajoAparte trabajoAparte) {
        return new TrabajoAparteResponse(
                trabajoAparte.getId(),
                trabajoAparte.getDescripcion(),
                trabajoAparte.getMonto()
        );
    }

    public List<TrabajoAparteResponse>toResponseList(List<TrabajoAparte> trabajoApartes) {
        return trabajoApartes
                .stream()
                .map(this::toResponse)
                .toList();
    }
}
