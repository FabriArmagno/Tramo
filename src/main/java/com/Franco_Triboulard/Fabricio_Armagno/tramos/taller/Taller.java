package com.Franco_Triboulard.Fabricio_Armagno.tramos.taller;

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
    private String direccion;

    @Column(nullable = false)
    private boolean activo = true;

}
