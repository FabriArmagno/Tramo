package com.Franco_Triboulard.Fabricio_Armagno.tramos.productor;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductorRepository extends JpaRepository<Productor, Long> {

    List<Productor> findByTalleresIdOrderByApellidoAscNombreAsc(Long tallerId);
}
