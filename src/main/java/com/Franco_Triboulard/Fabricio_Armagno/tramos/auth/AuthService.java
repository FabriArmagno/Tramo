package com.Franco_Triboulard.Fabricio_Armagno.tramos.auth;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.auth.dto.LoginRequest;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.auth.dto.UsuarioLogueadoResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.auth.mapper.AuthMapper;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.TokenService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.security.UsuarioActual;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Usuario;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.UsuarioService;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final AuthMapper authMapper;

    public record ResultadoLogin(String token, UsuarioLogueadoResponse usuario) {
    }

    @Transactional(readOnly = true)
    public ResultadoLogin login(LoginRequest request) {
        String email = UsuarioService.normalizarEmail(request.email());

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.password()));
        } catch (BadCredentialsException e) {
            // Mismo mensaje si el email no existe o la contraseña está mal: no revelamos qué emails existen.
            log.info("Login fallido para {}", email);
            throw credencialesInvalidas();
        } catch (DisabledException e) {
            // Spring chequea "deshabilitado" ANTES que la contraseña. Para no revelar que el email
            // existe, solo decimos "inactivo" si la contraseña es correcta.
            Usuario usuario = usuarioRepository.findByEmail(email).orElseThrow(this::credencialesInvalidas);
            if (!passwordEncoder.matches(request.password(), usuario.getPassword())) {
                throw credencialesInvalidas();
            }
            log.info("Login de usuario inactivo: {}", email);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El usuario está inactivo");
        }

        Usuario usuario = usuarioRepository.findByEmail(email).orElseThrow(this::credencialesInvalidas);

        if (usuario.getTaller() != null && !usuario.getTaller().isActivo()) {
            log.info("Login bloqueado por taller inactivo: {}", email);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El taller está inactivo");
        }

        log.info("Login exitoso: {} ({})", email, usuario.getRol());
        return new ResultadoLogin(tokenService.generar(usuario), authMapper.toUsuarioLogueado(usuario));
    }

    /**
     * Datos del usuario logueado. Se consulta la base para que, si lo desactivaron
     * después de loguearse, el front se entere al recargar.
     */
    @Transactional(readOnly = true)
    public UsuarioLogueadoResponse yo(UsuarioActual actual) {
        Usuario usuario = usuarioRepository.findByEmail(actual.email())
                .filter(Usuario::isActivo)
                .filter(u -> u.getTaller() == null || u.getTaller().isActivo())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión inválida"));
        return authMapper.toUsuarioLogueado(usuario);
    }

    private ResponseStatusException credencialesInvalidas() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email o contraseña incorrectos");
    }
}
