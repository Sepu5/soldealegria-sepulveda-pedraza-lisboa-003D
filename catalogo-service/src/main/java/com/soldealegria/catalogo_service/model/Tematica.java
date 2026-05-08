package com.soldealegria.catalogo_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tematica")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Tematica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTematica;

    private String nombre;
    private String descripcion;
    private Integer costoAdicional;
    private Boolean activa;
}