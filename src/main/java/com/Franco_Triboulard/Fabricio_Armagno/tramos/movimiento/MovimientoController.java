package com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.movimiento.dto.MovimientoRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.UsuarioActual;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroDetalleResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/movimiento")
@PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
@RequiredArgsConstructor
public class MovimientoController {
    private final MovimientoService movimientoService;

    @PostMapping("/{siniestroId}")
    public ResponseEntity<SiniestroDetalleResponse> registrarMovimiento(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long siniestroId,
            @Valid @RequestBody MovimientoRequest request) {
        UsuarioActual yo = UsuarioActual.de(jwt);

        return ResponseEntity.ok(movimientoService.registrarMovimiento(
                siniestroId, request, yo.tallerIdRequerido(), yo.usuarioId()));
    }
}
