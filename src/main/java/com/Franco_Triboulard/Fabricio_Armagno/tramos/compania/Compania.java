package com.Franco_Triboulard.Fabricio_Armagno.tramos.compania;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "compania")
@Data
public class Compania {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
}
