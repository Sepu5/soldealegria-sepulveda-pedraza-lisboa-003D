package com.soldealegria.personal_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "personal")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Personal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPersonal;

    private String nombreCompleto;
    private String email;
    private String telefono;

    private String tipoPersonal;

    private Integer tarifaBase;

    private Boolean disponible;
    private Boolean activo;
}