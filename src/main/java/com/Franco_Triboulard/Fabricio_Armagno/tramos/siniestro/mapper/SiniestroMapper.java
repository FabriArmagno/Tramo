package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.mapper;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.mapper.ProductorMapper;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.Siniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.NuevoSiniestroRequest;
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

    /**
     * El vehículo y el productor los busca y valida el servicio (que existan y sean del taller);
     * el mapper solo copia datos.
     */
    /*public Siniestro toEntity(NuevoSiniestroRequest r, Vehiculo vehiculo, Productor productor) {
        Siniestro s = new Siniestro();
        s.setNumeroSiniestro(r.numeroSiniestro().trim());
        s.setCompania(r.compania().trim());
        s.setFechaSiniestro(r.fechaSiniestro());
        s.setAsegurado(r.asegurado().trim());
        s.setTelefonoAsegurado(r.telefonoAsegurado());
        s.setDaniosDeclarados(r.daniosDeclarados());
        s.setNroPoliza(r.nroPoliza());
        s.setVehiculo(vehiculo);
        s.setProductor(productor);
        return s;
    }

    /** Vehículo y productor son LAZY: llamarlo dentro de la transacción del servicio. */
    /*public SiniestroResponse toResponse(Siniestro s) {
        return new SiniestroResponse(
                s.getId(),
                s.getNumeroSiniestro(),
                s.getCompania(),
                s.getFechaSiniestro(),
                s.getAsegurado(),
                s.getTelefonoAsegurado(),
                s.getDaniosDeclarados(),
                s.getNroPoliza(),
                s.getFechaIngresoTaller(),
                vehiculoMapper.toResponse(s.getVehiculo()),
                productorMapper.toResponse(s.getProductor())
        );
    }*/
}
