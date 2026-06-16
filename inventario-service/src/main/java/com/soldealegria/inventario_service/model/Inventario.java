package com.soldealegria.inventario_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

@Entity
@Table(name = "inventario")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Registro de stock asociado a un insumo")
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_inventario")
    @Schema(description = "Identificador unico del registro de inventario", example = "1")
    private Long idInventario;

    @NotNull(message = "El insumo asociado es obligatorio.")
    @Positive(message = "El id del insumo debe ser mayor a cero.")
    @Column(name = "id_insumo", nullable = false, unique = true)
    @Schema(description = "Identificador del insumo registrado en catalogo-service", example = "5")
    private Long idInsumo;

    @NotNull(message = "El stock es obligatorio.")
    @PositiveOrZero(message = "El stock debe ser mayor o igual a cero.")
    @Column(name = "stock", nullable = false)
    @Schema(description = "Cantidad actual disponible del insumo", example = "40")
    private Integer stock;

    @NotNull(message = "El stock minimo es obligatorio.")
    @PositiveOrZero(message = "El stock minimo debe ser mayor o igual a cero.")
    @Column(name = "stock_minimo", nullable = false)
    @Schema(description = "Cantidad minima recomendada antes de reponer stock", example = "10")
    private Integer stockMinimo;

    @Column(name = "activo", nullable = false)
    @Schema(description = "Indica si el registro de inventario se encuentra activo", example = "true")
    private Boolean activo;

    @PrePersist
    @PreUpdate
    public void applyDefaults() {
        if (activo == null) {
            activo = Boolean.TRUE;
        }
    }
}
