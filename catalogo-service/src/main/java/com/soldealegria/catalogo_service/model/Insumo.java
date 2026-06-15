package com.soldealegria.catalogo_service.model;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Table(name = "insumo")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Insumo del catalogo")
public class Insumo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_insumo")
    @Schema(description = "Id del insumo", example = "1")
    private Long idInsumo;

    @NotBlank(message = "El nombre es obligatorio.")
    @Column(name = "nombre", nullable = false, length = 120)
    @Schema(description = "Nombre del insumo", example = "Harina", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @NotBlank(message = "La unidad de medida es obligatoria.")
    @Column(name = "unidad_medida", nullable = false, length = 50)
    @Schema(description = "Unidad de medida del insumo", example = "Kilogramo", requiredMode = Schema.RequiredMode.REQUIRED)
    private String unidadMedida;

    @PositiveOrZero(message = "El costo unitario debe ser mayor o igual a cero.")
    @Column(name = "costo_unitario", nullable = false)
    @Schema(description = "Costo unitario del insumo", example = "1200")
    private Integer costoUnitario;

    @Column(name = "activo", nullable = false)
    @Schema(description = "Indica si el insumo esta activo", example = "true")
    private Boolean activo;

    @PrePersist
    @PreUpdate
    public void applyDefaults() {
        if (activo == null) {
            activo = Boolean.TRUE;
        }
    }
}
