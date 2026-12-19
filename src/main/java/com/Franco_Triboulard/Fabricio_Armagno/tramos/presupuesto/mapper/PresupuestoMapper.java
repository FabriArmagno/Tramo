package com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.mapper;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.Presupuesto;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.dto.PresupuestoResponse;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class PresupuestoMapper {
    public PresupuestoResponse toResponse(Presupuesto p) {
        return new PresupuestoResponse(
                p.getId(),
                p.getMontoPresupuestado(),
                p.getMontoFranquicia(),
                p.getTipoPresupuesto(),
                p.getEstadoPresupuesto(),
                p.getMotivoRechazo(),
                p.getEnviadoEn(),
                p.getRespondidoEn()
        );
    }

    public List<PresupuestoResponse> toResponseList(List<Presupuesto> presupuestos) {
        return presupuestos
                .stream()
                .sorted(Comparator.comparing(Presupuesto::getEnviadoEn))
                .map(this::toResponse)
                .toList();
    }
}
