package com.Franco_Triboulard.Fabricio_Armagno.tramos.security;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Rol;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class TokenService {

    private static final String ISSUER = "tramos-api";

    private final JwtEncoder jwtEncoder;
    private final SecurityProperties properties;

    public String generar(Usuario usuario) {
        Instant ahora = Instant.now();

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(usuario.getEmail())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(properties.tokenDuracion()))
                .claim(Claims.USUARIO_ID, usuario.getId())
                .claim(Claims.ROL, usuario.getRol().name());

        // Los claims nulos no se agregan: un SUPER_ADMIN no tiene tallerId, un ADMIN no tiene productorId.
        if (usuario.getTaller() != null && usuario.getRol() != Rol.PRODUCTOR) {
            claims.claim(Claims.TALLER_ID, usuario.getTaller().getId());
        }
        if (usuario.getProductor() != null) {
            claims.claim(Claims.PRODUCTOR_ID, usuario.getProductor().getId());
        }

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
    }
}
