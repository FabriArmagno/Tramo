package com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.UsuarioActual;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroDetalleProductorResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.siniestro.dto.SiniestroProductorResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/productor/siniestros")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PRODUCTOR')")
public class ProductorSiniestroController {
    private final SiniestroService siniestroService;

    @GetMapping
    public ResponseEntity<List<SiniestroProductorResponse>>listarSiniestros(@AuthenticationPrincipal Jwt jwt){
        Long productorId = UsuarioActual.de(jwt).productorIdRequerido();

        return ResponseEntity.ok(siniestroService.getSiniestrosByProductor(productorId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SiniestroDetalleProductorResponse>detalleSiniestro(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id){
        Long productorId = UsuarioActual.de(jwt).productorIdRequerido();
        return ResponseEntity.ok(siniestroService.getSiniestroByIdAndProductorId(id, productorId));
    }
}
