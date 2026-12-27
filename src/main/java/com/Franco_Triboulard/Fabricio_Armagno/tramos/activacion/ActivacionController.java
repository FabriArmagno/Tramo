package com.Franco_Triboulard.Fabricio_Armagno.tramos.activacion;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.activacion.dto.ActivarCuentaRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.activacion.dto.CuentaPendienteResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.activacion.dto.ValidarActivacionRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints públicos: el productor todavía no tiene contraseña, así que lo identifica el token del mail.
 * El token va en el body y no en la URL para que no quede en los logs del servidor.
 */
@RestController
@RequestMapping("/auth/activacion")
@RequiredArgsConstructor
public class ActivacionController {

    private final ActivacionService activacionService;

    /** El front lo llama al abrir el link, antes de mostrar el formulario de contraseña. */
    @PostMapping("/validar")
    public ResponseEntity<CuentaPendienteResponse> validar(@RequestBody @Valid ValidarActivacionRequest request) {
        return ResponseEntity.ok(activacionService.validar(request.token()));
    }

    /** Guarda la contraseña. No inicia sesión ni acepta la invitación. */
    @PostMapping
    public ResponseEntity<Void> activar(@RequestBody @Valid ActivarCuentaRequest request) {
        activacionService.activar(request.token(), request.password());
        return ResponseEntity.noContent().build();
    }
}
