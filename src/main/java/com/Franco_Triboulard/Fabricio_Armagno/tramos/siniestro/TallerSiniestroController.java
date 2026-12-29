package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.UsuarioActual;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.CambioProductorRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.NuevoSiniestroRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroDetalleResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/taller/siniestros")
@PreAuthorize("hasAnyRole('ADMIN', 'EMPLEADO')")
@RequiredArgsConstructor
public class TallerSiniestroController {
    private final SiniestroService siniestroService;

    @GetMapping
    public ResponseEntity<List<SiniestroResponse>>listarSiniestros(@AuthenticationPrincipal Jwt jwt) {
        Long tallerId = UsuarioActual.de(jwt).tallerIdRequerido();

        return ResponseEntity.ok(siniestroService.getSiniestrosByTaller(tallerId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SiniestroDetalleResponse>detalleSiniestro(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id){
        Long tallerId = UsuarioActual.de(jwt).tallerIdRequerido();
        return ResponseEntity.ok(siniestroService.getSiniestroByIdAndTallerId(id,tallerId));
    }

    @PostMapping
    public ResponseEntity<SiniestroResponse>crearSiniestro(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody NuevoSiniestroRequest request)
    {
        UsuarioActual yo = UsuarioActual.de(jwt);
        return ResponseEntity.ok(siniestroService.crearSiniestro(request, yo.tallerIdRequerido(), yo.usuarioId()));
    }

    @PatchMapping("/{id}/productor")
    public ResponseEntity<SiniestroDetalleResponse>cambiarProductor(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id,
            @RequestBody CambioProductorRequest request){
        UsuarioActual yo = UsuarioActual.de(jwt);

        return ResponseEntity.ok(siniestroService.cambiarProductor(id, request, yo.tallerIdRequerido(), yo.usuarioId()));
    }


}
