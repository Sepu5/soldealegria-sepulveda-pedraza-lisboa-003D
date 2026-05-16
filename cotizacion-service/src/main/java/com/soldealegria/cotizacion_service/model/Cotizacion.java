package com.soldealegria.cotizacion_service.model;

import java.time.LocalDateTime;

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

@Entity
@Table(name = "cotizacion", schema = "cotizacion_schema")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Cotizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cotizacion")
    private Long idCotizacion;

    @NotNull(message = "El evento asociado es obligatorio.")
    @Positive(message = "El id del evento debe ser mayor a cero.")
    @Column(name = "id_evento", nullable = false)
    private Long idEvento;

    @NotNull(message = "El cliente asociado es obligatorio.")
    @Positive(message = "El id del cliente debe ser mayor a cero.")
    @Column(name = "id_cliente", nullable = false)
    private Long idCliente;

    @NotNull(message = "El subtotal es obligatorio.")
    @PositiveOrZero(message = "El subtotal debe ser mayor o igual a cero.")
    @Column(name = "subtotal", nullable = false)
    private Integer subtotal;

    @PositiveOrZero(message = "El costo de traslado debe ser mayor o igual a cero.")
    @Column(name = "costo_traslado", nullable = false)
    private Integer costoTraslado;

    @PositiveOrZero(message = "El costo de personal debe ser mayor o igual a cero.")
    @Column(name = "costo_personal", nullable = false)
    private Integer costoPersonal;

    @PositiveOrZero(message = "El descuento debe ser mayor o igual a cero.")
    @Column(name = "descuento", nullable = false)
    private Integer descuento;

    @Column(name = "total", nullable = false)
    private Integer total;

    @Column(name = "estado_cotizacion", nullable = false, length = 50)
    private String estadoCotizacion;

    @Column(name = "fecha_generacion")
    private LocalDateTime fechaGeneracion;

    @PrePersist
    @PreUpdate
    public void applyDefaults() {
        if (costoTraslado == null) {
            costoTraslado = 0;
        }
        if (costoPersonal == null) {
            costoPersonal = 0;
        }
        if (descuento == null) {
            descuento = 0;
        }
        if (estadoCotizacion == null || estadoCotizacion.isBlank()) {
            estadoCotizacion = "PENDIENTE";
        }
        if (fechaGeneracion == null) {
            fechaGeneracion = LocalDateTime.now();
        }
    }
}
