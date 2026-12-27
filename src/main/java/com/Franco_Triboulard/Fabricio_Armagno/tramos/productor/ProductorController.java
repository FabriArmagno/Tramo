package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.CorregirEmailRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.NuevoProductorRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorEncontradoResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorInvitadoResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.UsuarioActual;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * Productores vistos por el ADMIN del taller.
 * Lo que hace el PRODUCTOR con sus invitaciones está en InvitacionController.
 */
@RestController
@RequestMapping("/productor")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class ProductorController {

    private final ProductorService productorService;

    /** Busca un productor por matrícula. 404 si no existe: entonces se lo crea con POST /productor/crear. */
    @GetMapping("/buscar")
    public ResponseEntity<ProductorEncontradoResponse> buscar(@RequestParam String matricula) {
        return ResponseEntity.ok(productorService.buscarPorMatricula(matricula));
    }

    /**
     * Da de alta un productor NUEVO y le manda la invitación al taller del ADMIN logueado.
     * Si la matrícula ya existe, 409: a ese productor se lo invita con POST /taller/invitaciones.
     */
    @PostMapping("/crear")
    public ResponseEntity<ProductorInvitadoResponse> crear(@AuthenticationPrincipal Jwt jwt,
                                                           @RequestBody @Valid NuevoProductorRequest request) {
        UsuarioActual admin = UsuarioActual.de(jwt);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productorService.crearProductor(request, admin.tallerIdRequerido(), admin.usuarioId()));
    }

    /** Corrige el email mal cargado de una cuenta sin activar. Solo el taller que la creó. */
    @PatchMapping("/{productorId}/email")
    public ResponseEntity<ProductorResponse> corregirEmail(@AuthenticationPrincipal Jwt jwt,
                                                           @PathVariable Long productorId,
                                                           @RequestBody @Valid CorregirEmailRequest request) {
        Long tallerId = UsuarioActual.de(jwt).tallerIdRequerido();
        return ResponseEntity.ok(productorService.corregirEmail(productorId, request.email(), tallerId));
    }
}
