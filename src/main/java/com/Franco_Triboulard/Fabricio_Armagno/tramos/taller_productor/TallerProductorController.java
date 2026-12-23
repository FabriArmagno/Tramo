package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.dto.ProductorResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.UsuarioActual;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/taller/productores")
@RequiredArgsConstructor
public class TallerProductorController {
    private final TallerProductorService tallerProductorService;

    @GetMapping
    public List<ProductorResponse>getProductoresPorTaller(@AuthenticationPrincipal Jwt jwt) {
        Long tallerId = UsuarioActual.de(jwt).tallerIdRequerido();

        return tallerProductorService.obtenerProductoresPorTaller(tallerId);
    }
}
