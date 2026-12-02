package com.Franco_Triboulard.Fabricio_Armagno.tramos.auth;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.auth.dto.LoginRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.auth.dto.UsuarioLogueadoResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.SecurityProperties;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.UsuarioActual;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final SecurityProperties properties;

    /** Un solo login para todos los roles. El rol viaja en el token y en la respuesta. */
    @PostMapping("/login")
    public ResponseEntity<UsuarioLogueadoResponse> login(@RequestBody @Valid LoginRequest request) {
        AuthService.ResultadoLogin resultado = authService.login(request);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie(resultado.token(), properties.tokenDuracion()).toString())
                .body(resultado.usuario());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO).toString())
                .build();
    }

    /** El front lo llama al arrancar para saber si hay sesión y quién es. */
    @GetMapping("/me")
    public UsuarioLogueadoResponse me(@AuthenticationPrincipal Jwt jwt) {
        return authService.yo(UsuarioActual.de(jwt));
    }

    private ResponseCookie cookie(String valor, Duration duracion) {
        return ResponseCookie.from(SecurityProperties.COOKIE_TOKEN, valor)
                .httpOnly(true)
                .secure(properties.cookieSecure())
                .sameSite(properties.cookieSameSite())
                .path("/")
                .maxAge(duracion)
                .build();
    }
}
