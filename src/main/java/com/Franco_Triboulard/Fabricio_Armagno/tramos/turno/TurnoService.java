package com.Franco_Triboulard.Fabricio_Armagno.tramos.turno;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.Siniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.turno.enums.TipoTurno;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class TurnoService {
    private final TurnoRepository turnoRepository;

    public Turno crearTurno(TipoTurno tipo, LocalDate fecha, LocalTime hora, Siniestro siniestro){
        Turno turno = new Turno();
        turno.setFecha(fecha);
        turno.setHora(hora);
        turno.setTipoTurno(tipo);
        siniestro.agregarTurno(turno);
        return turno;
    }
}
