package com.Franco_Triboulard.Fabricio_Armagno.tramos.compania;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CompaniaService {
    private final CompaniaRepository companiaRepository;

    public Compania obtener(Long id){
        return companiaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compania no encontrada"));
    }
}
