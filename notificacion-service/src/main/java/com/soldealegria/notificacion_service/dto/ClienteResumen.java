package com.soldealegria.notificacion_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Resumen del cliente obtenido desde cliente-service")
public class ClienteResumen {

    @Schema(description = "Id del cliente", example = "5")
    private Long idCliente;

    @Schema(description = "Nombre completo del cliente", example = "Camila Rojas Soto")
    private String nombreCompleto;

    @Schema(description = "Correo del cliente", example = "camila.rojas@email.com")
    private String email;
}
