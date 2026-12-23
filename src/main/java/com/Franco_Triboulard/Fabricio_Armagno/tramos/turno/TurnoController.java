package com.Franco_Triboulard.Fabricio_Armagno.tramos.turno;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.UsuarioActual;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.turno.dto.TurnoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
@RequestMapping("/taller/turnos")
public class TurnoController {
    private final TurnoService turnoService;

    @GetMapping
    public ResponseEntity<List<TurnoResponse>>obtenerTurnosPorTaller(@AuthenticationPrincipal Jwt jwt, @RequestParam LocalDate desde, @RequestParam LocalDate hasta){
        Long idTaller = UsuarioActual.de(jwt).tallerIdRequerido();

        return ResponseEntity.ok(turnoService.obtenerTurnosPorTaller(idTaller, desde, hasta));
    }
}
