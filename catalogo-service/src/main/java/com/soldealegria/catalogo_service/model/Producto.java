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
@Table(name = "producto")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Producto del catalogo")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    @Schema(description = "Id del producto", example = "1")
    private Long idProducto;

    @NotBlank(message = "El nombre es obligatorio.")
    @Column(name = "nombre", nullable = false, length = 120)
    @Schema(description = "Nombre del producto", example = "Globos metalicos", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @Column(name = "descripcion", length = 255)
    @Schema(description = "Descripcion del producto", example = "Pack de 10 globos metalicos surtidos")
    private String descripcion;

    @Column(name = "categoria", length = 100)
    @Schema(description = "Categoria del producto", example = "Decoracion")
    private String categoria;

    @PositiveOrZero(message = "El precio unitario debe ser mayor o igual a cero.")
    @Column(name = "precio_unitario", nullable = false)
    @Schema(description = "Precio unitario del producto", example = "3500")
    private Integer precioUnitario;

    @Column(name = "activo", nullable = false)
    @Schema(description = "Indica si el producto esta activo", example = "true")
    private Boolean activo;

    @PrePersist
    @PreUpdate
    public void applyDefaults() {
        if (activo == null) {
            activo = Boolean.TRUE;
        }
    }
}
