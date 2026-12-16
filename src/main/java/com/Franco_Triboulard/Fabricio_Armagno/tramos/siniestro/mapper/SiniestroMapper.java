package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.mapper;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.mapper.ProductorMapper;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.Siniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.NuevoSiniestroRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroProductorResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.vehiculo.Vehiculo;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.vehiculo.mapper.VehiculoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SiniestroMapper {

    private final VehiculoMapper vehiculoMapper;
    private final ProductorMapper productorMapper;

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
                s.getFechaSiniestro(),
                s.getAseguradoNombre(),
                s.getAseguradoTelefono(),
                s.getDaniosDeclarados(),
                s.getNroPoliza(),
                s.getEstadoActual(),
                s.isFueraDelTaller(),
                s.getFechaCreacion(),
                vehiculoMapper.toResponse(s.getVehiculo()),
                productorMapper.toResponse(s.getProductor())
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

    private static String trimONull(String valor) {
        if (valor == null) {
            return null;
        }
        String t = valor.trim();
        return t.isEmpty() ? null : t;
    }
}
