package com.Franco_Triboulard.Fabricio_Armagno.tramos.compania;

import jakarta.persistence.*;

@Entity
@Table(name = "compania")
public class Compania {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
}
