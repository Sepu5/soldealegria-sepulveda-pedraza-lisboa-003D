package com.soldealegria.inventario_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class DescontarStockRequest {

    @NotNull(message = "La cantidad a descontar es obligatoria.")
    @Positive(message = "La cantidad a descontar debe ser mayor a cero.")
    private Integer cantidad;
}
