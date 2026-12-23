package com.Franco_Triboulard.Fabricio_Armagno.tramos.turno;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.Siniestro;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.turno.dto.TurnoResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.turno.enums.TipoTurno;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.turno.mapper.TurnoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TurnoService {
    private final TurnoRepository turnoRepository;
    private final TurnoMapper turnoMapper;

    public Turno crearTurno(TipoTurno tipo, LocalDate fecha, LocalTime hora, Siniestro siniestro){
        Turno turno = new Turno();
        turno.setFecha(fecha);
        turno.setHora(hora);
        turno.setTipoTurno(tipo);
        siniestro.agregarTurno(turno);
        return turno;
    }

    public List<TurnoResponse> obtenerTurnosPorTaller(Long idTaller, LocalDate desde, LocalDate hasta){
        if(desde.isAfter(hasta)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha 'desde' es despues de la fecha 'hasta'");
        }
        return turnoMapper.toResponseList(turnoRepository.turnosPorTaller(idTaller, desde, hasta));
    }
}
