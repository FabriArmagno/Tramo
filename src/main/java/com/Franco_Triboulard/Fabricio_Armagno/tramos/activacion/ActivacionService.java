package com.Franco_Triboulard.Fabricio_Armagno.tramos.activacion;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.activacion.dto.CuentaPendienteResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Usuario;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ActivacionService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final TokenActivacionRepository tokenActivacionRepository;
    private final UsuarioService usuarioService;

    /**
     * Devuelve el token original, que solo existe acá: hay que mandarlo por mail y no loguearlo.
     * No anula los anteriores: si dos talleres invitan a la misma cuenta pendiente, sirven los dos links.
     */
    @Transactional
    public String generarToken(Usuario usuario) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokenActivacionRepository.save(TokenActivacion.nuevo(usuario, hash(token), LocalDateTime.now()));
        return token;
    }

    @Transactional
    public void anularTokens(Usuario usuario) {
        tokenActivacionRepository.deleteByUsuarioId(usuario.getId());
    }

    @Transactional(readOnly = true)
    public CuentaPendienteResponse validar(String token) {
        Usuario usuario = exigirUsable(tokenActivacionRepository.findByTokenHash(hash(token)), LocalDateTime.now()).getUsuario();
        return new CuentaPendienteResponse(usuario.getNombre(), usuario.getApellido(), usuario.getEmail());
    }

    @Transactional
    public void activar(String token, String password) {
        LocalDateTime ahora = LocalDateTime.now();
        TokenActivacion tokenActivacion = exigirUsable(tokenActivacionRepository.buscarParaActivar(hash(token)), ahora);
        usuarioService.activar(tokenActivacion.getUsuario(), password);
        tokenActivacion.marcarUsado(ahora);
    }

    private TokenActivacion exigirUsable(Optional<TokenActivacion> buscado, LocalDateTime ahora) {
        TokenActivacion token = buscado.orElseThrow(this::linkInvalido);
        if (!token.getUsuario().isPendienteDeActivacion()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La cuenta ya está activada: iniciá sesión");
        }
        if (token.getUsadoEn() != null || token.estaVencido(ahora)) {
            throw linkInvalido();
        }
        return token;
    }

    private ResponseStatusException linkInvalido() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "El link no es válido o ya venció: pedile al taller que te lo reenvíe");
    }

    private static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
