package com.soldealegria.evento_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "evento")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEvento;

    private Long idCliente;
    private Long idPack;

    private LocalDate fechaEvento;
    private LocalTime horaInicio;

    private Integer duracionHoras;

    private String direccion;
    private String comuna;

    private Integer cantidadAdultos;
    private Integer cantidadNinos;

    private String restriccionesAlimentarias;
    private String estadoEvento;
}