package com.soldealegria.inventario_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "Datos necesarios para descontar stock de un inventario")
public class DescontarStockRequest {

    @NotNull(message = "La cantidad a descontar es obligatoria.")
    @Positive(message = "La cantidad a descontar debe ser mayor a cero.")
    @Schema(description = "Cantidad de unidades que se descontaran del stock", example = "3")
    private Integer cantidad;
}
