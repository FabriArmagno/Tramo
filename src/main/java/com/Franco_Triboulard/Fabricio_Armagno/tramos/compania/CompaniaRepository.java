package com.Franco_Triboulard.Fabricio_Armagno.tramos.compania;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CompaniaRepository extends JpaRepository<Compania, Integer> {
    Optional<Compania> findById(Long id);
}
