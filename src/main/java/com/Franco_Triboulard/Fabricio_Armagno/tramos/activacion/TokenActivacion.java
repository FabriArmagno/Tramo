package com.Franco_Triboulard.Fabricio_Armagno.tramos.activacion;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.usuario.Usuario;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Link de un solo uso para que el dueño de una cuenta nueva elija su contraseña.
 * Se guarda solo el hash: el token original viaja en el mail y no se puede recuperar desde la base.
 */
@Entity
@Table(name = "token_activacion")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TokenActivacion {

    public static final Duration VIGENCIA = Duration.ofDays(7);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn;

    @Column(name = "vence_en", nullable = false)
    private LocalDateTime venceEn;

    @Column(name = "usado_en")
    private LocalDateTime usadoEn;

    public static TokenActivacion nuevo(Usuario usuario, String tokenHash, LocalDateTime ahora) {
        TokenActivacion token = new TokenActivacion();
        token.usuario = usuario;
        token.tokenHash = tokenHash;
        token.creadoEn = ahora;
        token.venceEn = ahora.plus(VIGENCIA);
        return token;
    }

    public boolean estaVencido(LocalDateTime ahora) {
        return !ahora.isBefore(venceEn);
    }

    public void marcarUsado(LocalDateTime ahora) {
        this.usadoEn = ahora;
    }
}
