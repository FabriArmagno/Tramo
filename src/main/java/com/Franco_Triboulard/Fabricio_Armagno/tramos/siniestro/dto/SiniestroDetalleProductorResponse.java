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

/**
 * Detalle que ve el productor. Igual al del taller, pero sin el proveedor de repuestos.
 * Un dato nuevo del taller no le llega salvo que se agregue acá.
 */
public record SiniestroDetalleProductorResponse(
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
        VehiculoResponse vehiculoResponse,
        String nombreAsegurado,
        String telefonoAsegurado,
        ProductorResponse productorResponse,
        TallerResumenResponse tallerResponse,
        List<MovimientoResponse> movimientos,
        List<PresupuestoResponse> presupuesto,
        List<TrabajoAparteResponse> trabajoApartes
) {}
