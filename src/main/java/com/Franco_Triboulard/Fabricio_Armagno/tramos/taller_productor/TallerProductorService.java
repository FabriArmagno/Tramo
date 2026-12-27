package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.ProductorRepository;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.TallerService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.dto.InvitacionResponse;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.enums.EstadoVinculo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

/** El vínculo taller–productor (la relación ya aceptada). Las invitaciones están en InvitacionService. */
@Service
@RequiredArgsConstructor
public class TallerProductorService {
    private final TallerProductorRepository tallerProductorRepository;
    private final ProductorRepository productorRepository;
    private final TallerService tallerService;

    /** Para asignar un productor a un siniestro: tiene que estar ACTIVO en el taller. */
    public Productor obtenerProductorActivo(Long tallerId, Long productorId){
        if(productorId == null){
            return null;
        }

        boolean activo = tallerProductorRepository.existsByTallerIdAndProductorIdAndEstadoVinculo(
                tallerId, productorId, EstadoVinculo.ACTIVO);

        if(!activo){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El productor no esta activado en tu taller");
        }

        return productorRepository.getReferenceById(productorId);
    }

    public boolean estaActivo(Long tallerId, Long productorId) {
        return tallerProductorRepository.existsByTallerIdAndProductorIdAndEstadoVinculo(
                tallerId, productorId, EstadoVinculo.ACTIVO);
    }

    @Transactional
    public TallerProductor activarVinculo(Taller taller, Productor productor, LocalDateTime ahora) {
        TallerProductor vinculo = tallerProductorRepository.findByTallerIdAndProductorId(taller.getId(), productor.getId())
                .map(existente -> {
                    existente.reactivar(ahora);
                    return existente;
                })
                .orElseGet(() -> TallerProductor.activo(taller, productor, ahora));
        return tallerProductorRepository.save(vinculo);
    }
}
