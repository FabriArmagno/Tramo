package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller;

import com.Franco_Triboulard.Fabricio_Armagno.tramos.taller_productor.TallerProductor;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "taller")
@Data
public class Taller {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false)
    private boolean activo = true;

}
