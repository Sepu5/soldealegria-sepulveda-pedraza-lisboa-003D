package com.soldealegria.cotizacion_service.config;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "Respuesta de error utilizada por el servicio")
public class ErrorResponse {

    @Schema(description = "Codigo HTTP asociado al error", example = "400")
    private int status;

    @Schema(description = "Detalle del error entregado por el servicio", example = "idEvento: El evento asociado es obligatorio.")
    private String message;

    @Schema(description = "Fecha y hora en que se genero el error", example = "2026-06-14T15:30:00")
    private LocalDateTime timestamp;
}
