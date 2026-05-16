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
@Table(name = "insumo", schema = "catalogo_schema")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Insumo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_insumo")
    private Long idInsumo;

    @NotBlank(message = "El nombre es obligatorio.")
    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @NotBlank(message = "La unidad de medida es obligatoria.")
    @Column(name = "unidad_medida", nullable = false, length = 50)
    private String unidadMedida;

    @PositiveOrZero(message = "El costo unitario debe ser mayor o igual a cero.")
    @Column(name = "costo_unitario", nullable = false)
    private Integer costoUnitario;

    @Column(name = "activo", nullable = false)
    private Boolean activo;

    @PrePersist
    @PreUpdate
    public void applyDefaults() {
        if (activo == null) {
            activo = Boolean.TRUE;
        }
    }
}
