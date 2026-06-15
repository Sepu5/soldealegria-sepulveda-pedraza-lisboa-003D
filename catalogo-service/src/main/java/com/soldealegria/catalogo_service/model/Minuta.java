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
@Table(name = "minuta")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Minuta (menu) del catalogo")
public class Minuta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_minuta")
    @Schema(description = "Id de la minuta", example = "1")
    private Long idMinuta;

    @NotBlank(message = "El nombre es obligatorio.")
    @Column(name = "nombre", nullable = false, length = 120)
    @Schema(description = "Nombre de la minuta", example = "Menu infantil", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @Column(name = "tipo_minuta", length = 100)
    @Schema(description = "Tipo de minuta", example = "Infantil")
    private String tipoMinuta;

    @PositiveOrZero(message = "El precio base debe ser mayor o igual a cero.")
    @Column(name = "precio_base", nullable = false)
    @Schema(description = "Precio base de la minuta", example = "8000")
    private Integer precioBase;

    @Column(name = "activa", nullable = false)
    @Schema(description = "Indica si la minuta esta activa", example = "true")
    private Boolean activa;

    @PrePersist
    @PreUpdate
    public void applyDefaults() {
        if (activa == null) {
            activa = Boolean.TRUE;
        }
    }
}
