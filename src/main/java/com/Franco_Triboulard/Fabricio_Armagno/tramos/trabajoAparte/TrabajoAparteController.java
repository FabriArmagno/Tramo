package com.Franco_Triboulard.Fabricio_Armagno.tramos.trabajoAparte;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.UsuarioActual;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroDetalleResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.trabajoAparte.dto.NuevoTrabajoAparteRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/trabajo-aparte")
@PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
@RequiredArgsConstructor
public class TrabajoAparteController {
    private final TrabajoAparteService trabajoAparteService;

    @PostMapping("/{siniestroId}")
    public ResponseEntity<SiniestroDetalleResponse> agregar(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long siniestroId,
            @Valid @RequestBody NuevoTrabajoAparteRequest request) {
        UsuarioActual yo = UsuarioActual.de(jwt);

        return ResponseEntity.ok(trabajoAparteService.agregar(
                siniestroId, request, yo.tallerIdRequerido(), yo.usuarioId()));
    }

    @DeleteMapping("/{trabajoId}")
    public ResponseEntity<SiniestroDetalleResponse> quitar(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long trabajoId) {
        UsuarioActual yo = UsuarioActual.de(jwt);

        return ResponseEntity.ok(trabajoAparteService.quitar(trabajoId, yo.tallerIdRequerido(), yo.usuarioId()));
    }
}
