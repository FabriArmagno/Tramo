package com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.Siniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.enums.EstadoSiniestro;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class MovimientoService {
    public Movimiento nuevoMovimiento(Siniestro s, EstadoSiniestro estado, String observacion){
        Movimiento movimiento = new Movimiento();
        movimiento.setEstado(estado);
        movimiento.setObservacion(observacion);
        movimiento.setFechaHora(LocalDateTime.now());
        s.agregarMovimiento(movimiento);

        if(estado!=null){
            s.setEstadoActual(estado);
        }

        return movimiento;
    }
}
