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
@Table(name = "minuta", schema = "catalogo_schema")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Minuta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_minuta")
    private Long idMinuta;

    @NotBlank(message = "El nombre es obligatorio.")
    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @Column(name = "tipo_minuta", length = 100)
    private String tipoMinuta;

    @PositiveOrZero(message = "El precio base debe ser mayor o igual a cero.")
    @Column(name = "precio_base", nullable = false)
    private Integer precioBase;

    @Column(name = "activa", nullable = false)
    private Boolean activa;

    @PrePersist
    @PreUpdate
    public void applyDefaults() {
        if (activa == null) {
            activa = Boolean.TRUE;
        }
    }
}
