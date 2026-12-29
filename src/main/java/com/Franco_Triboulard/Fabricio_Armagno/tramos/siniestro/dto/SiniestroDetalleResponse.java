package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento.dto.MovimientoResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.dto.PresupuestoResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.enums.EstadoSiniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.dto.TallerResumenResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.trabajoAparte.dto.TrabajoAparteResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.vehiculo.dto.VehiculoResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record SiniestroDetalleResponse(
        Long id,
        String numeroSiniestro,
        String compania,
        LocalDate fechaSiniestro,
        LocalDateTime fechaCreacion,
        String poliza,
        String daniosDeclarados,
        EstadoSiniestro estadoActual,
        boolean fueraDelTaller,
        LocalDate llegadaEstimadaRepuestos,
        String proveedorRepuestos,
        VehiculoResponse vehiculoResponse,
        String nombreAsegurado,
        String telefonoAsegurado,
        ProductorResponse productorResponse,
        TallerResumenResponse tallerResponse,
        List<MovimientoResponse>movimientos,
        List<PresupuestoResponse> presupuesto,
        List<TrabajoAparteResponse>trabajoApartes
) {}
