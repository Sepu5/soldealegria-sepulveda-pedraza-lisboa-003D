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
import io.swagger.v3.oas.annotations.media.Schema;

@Entity
@Table(name = "cotizacion")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Cotizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cotizacion")
    @Schema(description = "Id de la cotizacion", example = "1")
    private Long idCotizacion;

    @NotNull(message = "El evento asociado es obligatorio.")
    @Positive(message = "El id del evento debe ser mayor a cero.")
    @Column(name = "id_evento", nullable = false)
    @Schema(description = "Id del evento asociado", example = "3")
    private Long idEvento;

    @NotNull(message = "El cliente asociado es obligatorio.")
    @Positive(message = "El id del cliente debe ser mayor a cero.")
    @Column(name = "id_cliente", nullable = false)
    @Schema(description = "Id del cliente asociado", example = "2")
    private Long idCliente;

    @NotNull(message = "El subtotal es obligatorio.")
    @PositiveOrZero(message = "El subtotal debe ser mayor o igual a cero.")
    @Column(name = "subtotal", nullable = false)
    @Schema(description = "Valor base de la cotizacion antes de costos adicionales y descuentos", example = "120000")
    private Integer subtotal;

    @PositiveOrZero(message = "El costo de traslado debe ser mayor o igual a cero.")
    @Column(name = "costo_traslado", nullable = false)
    @Schema(description = "Costo asociado al traslado del evento", example = "15000")
    private Integer costoTraslado;

    @PositiveOrZero(message = "El costo de personal debe ser mayor o igual a cero.")
    @Column(name = "costo_personal", nullable = false)
    @Schema(description = "Costo asociado al personal requerido", example = "50000")
    private Integer costoPersonal;

    @PositiveOrZero(message = "El descuento debe ser mayor o igual a cero.")
    @Column(name = "descuento", nullable = false)
    @Schema(description = "Descuento aplicado a la cotizacion", example = "10000")
    private Integer descuento;

    @Column(name = "total", nullable = false)
    @Schema(description = "Total calculado de la cotizacion", example = "175000")
    private Integer total;

    @Column(name = "estado_cotizacion", nullable = false, length = 50)
    @Schema(description = "Estado actual de la cotizacion", example = "PENDIENTE")
    private String estadoCotizacion;

    @Column(name = "fecha_generacion")
    @Schema(description = "Fecha y hora en que se genero la cotizacion", example = "2026-06-14T10:30:00")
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
