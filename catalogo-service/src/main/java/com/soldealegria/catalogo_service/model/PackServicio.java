package com.soldealegria.catalogo_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "pack_servicio")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PackServicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPack;

    private Long idMinuta;
    private Long idTematica;

    private String nombre;
    private String descripcion;
    private Integer precioBase;
    private Boolean activo;
}