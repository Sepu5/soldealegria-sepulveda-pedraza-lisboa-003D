package com.soldealegria.cotizacion_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cotizacion")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Cotizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCotizacion;

    private Long idEvento;
    private Long idCliente;

    private Integer subtotal;
    private Integer costoTraslado;
    private Integer costoPersonal;
    private Integer descuento;
    private Integer total;

    private String estadoCotizacion;
}