package com.soldealegria.cotizacion_service.config;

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

    @Schema(description = "Momento en que se genero el error en milisegundos", example = "1718370000000")
    private long timestamp;
}
