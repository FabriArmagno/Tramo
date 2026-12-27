package com.Franco_Triboulard.Fabricio_Armagno.tramos.activacion;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface TokenActivacionRepository extends JpaRepository<TokenActivacion, Long> {

    Optional<TokenActivacion> findByTokenHash(String tokenHash);

    /** Bloquea la fila: si llegan dos activaciones con el mismo link a la vez, solo una guarda la contraseña. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TokenActivacion t where t.tokenHash = :tokenHash")
    Optional<TokenActivacion> buscarParaActivar(String tokenHash);

    void deleteByUsuarioId(Long usuarioId);
}
