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
@Table(name = "tematica")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Tematica del catalogo")
public class Tematica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tematica")
    @Schema(description = "Id de la tematica", example = "1")
    private Long idTematica;

    @NotBlank(message = "El nombre es obligatorio.")
    @Column(name = "nombre", nullable = false, length = 120)
    @Schema(description = "Nombre de la tematica", example = "Superheroes", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @Column(name = "descripcion", length = 255)
    @Schema(description = "Descripcion de la tematica", example = "Decoracion y ambientacion de superheroes")
    private String descripcion;

    @PositiveOrZero(message = "El costo adicional debe ser mayor o igual a cero.")
    @Column(name = "costo_adicional", nullable = false)
    @Schema(description = "Costo adicional de la tematica", example = "15000")
    private Integer costoAdicional;

    @Column(name = "activa", nullable = false)
    @Schema(description = "Indica si la tematica esta activa", example = "true")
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
