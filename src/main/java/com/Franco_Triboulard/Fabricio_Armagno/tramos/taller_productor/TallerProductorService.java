package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.Productor;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.productor.ProductorRepository;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller.TallerService;
import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.enums.EstadoVinculo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TallerProductorService {
    private final TallerProductorRepository tallerProductorRepository;
    private final ProductorRepository productorRepository;
    private final TallerService tallerService;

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

    /**
     * Invita al productor al taller: el vínculo queda INVITADO hasta que el productor lo acepte.
     * - Sin vínculo previo: se crea.
     * - DESVINCULADO: se reutiliza la fila y se lo vuelve a invitar (tiene que aceptar de nuevo).
     * - INVITADO o ACTIVO: 409.
     */
    @Transactional
    public TallerProductor vincular(Long tallerId, Productor productor){
        TallerProductor vinculo = tallerProductorRepository.findByTallerIdAndProductorId(tallerId, productor.getId())
                .orElseGet(TallerProductor::new);

        if (vinculo.getId() != null) {
            switch (vinculo.getEstadoVinculo()) {
                case INVITADO -> throw new ResponseStatusException(HttpStatus.CONFLICT, "El productor ya tiene una invitación pendiente");
                case ACTIVO -> throw new ResponseStatusException(HttpStatus.CONFLICT, "El productor ya está vinculado a tu taller");
                case DESVINCULADO -> {}
            }
        } else {
            vinculo.setTaller(tallerService.referencia(tallerId));
            vinculo.setProductor(productor);
        }

        vinculo.setEstadoVinculo(EstadoVinculo.INVITADO);
        vinculo.setInvitadoEn(LocalDateTime.now());
        vinculo.setActivadoEn(null); // se completa cuando el productor acepta la invitación
        vinculo.setDesvinculadoEn(null);
        return tallerProductorRepository.save(vinculo);
    }
}
