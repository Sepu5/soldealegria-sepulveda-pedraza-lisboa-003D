package com.soldealegria.catalogo_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tematica", schema = "catalogo_schema")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Tematica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tematica")
    private Long idTematica;

    @NotBlank(message = "El nombre es obligatorio.")
    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @Column(name = "descripcion", length = 255)
    private String descripcion;

    @PositiveOrZero(message = "El costo adicional debe ser mayor o igual a cero.")
    @Column(name = "costo_adicional", nullable = false)
    private Integer costoAdicional;

    @Column(name = "activa", nullable = false)
    private Boolean activa;

    @PrePersist
    @PreUpdate
    public void applyDefaults() {
        if (costoAdicional == null) {
            costoAdicional = 0;
        }
        if (activa == null) {
            activa = Boolean.TRUE;
        }
    }
}
