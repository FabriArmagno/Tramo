package com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.enums.EstadoPresupuesto;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.enums.TipoPresupuesto;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PresupuestoResponse(
        Long id,
        BigDecimal monto,
        BigDecimal montoFranquicia,
        TipoPresupuesto tipoPresupuesto,
        EstadoPresupuesto estadoPresupuesto,
        String motivoRechazo,
        LocalDate enviadoEn,
        LocalDate respondidoEn
) {
}
