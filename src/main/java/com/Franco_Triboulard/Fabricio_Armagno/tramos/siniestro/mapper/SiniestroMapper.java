package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.mapper;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento.mapper.MovimientoMapper;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.presupuesto.mapper.PresupuestoMapper;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.mapper.ProductorMapper;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.Siniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.NuevoSiniestroRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroDetalleProductorResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroDetalleResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroProductorResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.mapper.TallerMapper;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.trabajoAparte.mapper.TrabajoAparteMapper;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.vehiculo.Vehiculo;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.vehiculo.mapper.VehiculoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SiniestroMapper {

    private final VehiculoMapper vehiculoMapper;
    private final ProductorMapper productorMapper;
    private final PresupuestoMapper presupuestoMapper;
    private final MovimientoMapper movimientoMapper;
    private final TrabajoAparteMapper trabajoAparteMapper;
    private final TallerMapper tallerMapper;

    public Siniestro toEntity(NuevoSiniestroRequest r, Vehiculo vehiculo, Productor productor) {
        Siniestro s = new Siniestro();
        s.setNroSiniestro(r.numeroSiniestro().trim());
        s.setFechaSiniestro(r.fechaSiniestro());
        s.setAseguradoNombre(r.nombreAsegurado().trim());
        s.setAseguradoTelefono(trimONull(r.telefonoAsegurado()));
        s.setDaniosDeclarados(trimONull(r.daniosDeclarados()));
        s.setNroPoliza(trimONull(r.nroPoliza()));
        s.setVehiculo(vehiculo);
        s.setProductor(productor);
        return s;
    }

    public SiniestroResponse toResponse(Siniestro s) {
        if (s == null) {
            return null;
        }
        return new SiniestroResponse(
                s.getId(),
                s.getNroSiniestro(),
                s.getCompania() != null ? s.getCompania().getNombre() : null,
                s.getAseguradoNombre(),
                s.getAseguradoTelefono(),
                s.getDaniosDeclarados(),
                s.getNroPoliza(),
                s.getEstadoActual(),
                s.isFueraDelTaller(),
                s.getFechaCreacion(),
                vehiculoMapper.toResponse(s.getVehiculo()),
                nombreProductor(s.getProductor())
        );
    }

    public SiniestroProductorResponse toResponseProductor(Siniestro s) {
        if (s == null) {
            return null;
        }
        return new SiniestroProductorResponse(
                s.getId(),
                s.getNroSiniestro(),
                s.getCompania() != null ? s.getCompania().getNombre() : null,
                s.getFechaSiniestro(),
                s.getAseguradoNombre(),
                s.getAseguradoTelefono(),
                s.getDaniosDeclarados(),
                s.getNroPoliza(),
                s.getEstadoActual(),
                s.isFueraDelTaller(),
                s.getFechaCreacion(),
                vehiculoMapper.toResponse(s.getVehiculo())
        );
    }

    public SiniestroDetalleResponse toResponseDetalle(Siniestro s) {
        if (s == null) {
            return null;
        }

        return new SiniestroDetalleResponse(
                s.getId(),
                s.getNroSiniestro(),
                s.getCompania().getNombre(),
                s.getFechaSiniestro(),
                s.getFechaCreacion(),
                s.getNroPoliza(),
                s.getDaniosDeclarados(),
                s.getEstadoActual(),
                s.isFueraDelTaller(),
                s.getLlegadaEstimadaRepuestos(),
                s.getProveedorRepuestos(),
                vehiculoMapper.toResponse(s.getVehiculo()),
                s.getAseguradoNombre(),
                s.getAseguradoTelefono(),
                productorMapper.toResponse(s.getProductor()),
                tallerMapper.toResumenResponse(s.getTaller()),
                movimientoMapper.toResponseList(s.getMovimientos()),
                presupuestoMapper.toResponseList(s.getPresupuestos()),
                trabajoAparteMapper.toResponseList(s.getTrabajosAparte())
        );
    }

    public SiniestroDetalleProductorResponse toResponseDetalleProductor(Siniestro s) {
        if (s == null) {
            return null;
        }

        return new SiniestroDetalleProductorResponse(
                s.getId(),
                s.getNroSiniestro(),
                s.getCompania().getNombre(),
                s.getFechaSiniestro(),
                s.getFechaCreacion(),
                s.getNroPoliza(),
                s.getDaniosDeclarados(),
                s.getEstadoActual(),
                s.isFueraDelTaller(),
                s.getLlegadaEstimadaRepuestos(),
                vehiculoMapper.toResponse(s.getVehiculo()),
                s.getAseguradoNombre(),
                s.getAseguradoTelefono(),
                productorMapper.toResponse(s.getProductor()),
                tallerMapper.toResumenResponse(s.getTaller()),
                movimientoMapper.toResponseList(s.getMovimientos()),
                presupuestoMapper.toResponseList(s.getPresupuestos()),
                trabajoAparteMapper.toResponseList(s.getTrabajosAparte())
        );
    }

    /** El productor es opcional: null si el siniestro no tiene. */
    private static String nombreProductor(Productor p) {
        if (p == null) {
            return null;
        }
        return p.getUsuario().getNombre() + " " + p.getUsuario().getApellido();
    }

    private static String trimONull(String valor) {
        if (valor == null) {
            return null;
        }
        String t = valor.trim();
        return t.isEmpty() ? null : t;
    }
}
