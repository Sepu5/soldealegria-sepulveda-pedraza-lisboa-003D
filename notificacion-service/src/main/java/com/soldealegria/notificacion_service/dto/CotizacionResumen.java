package com.soldealegria.notificacion_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Resumen de la cotizacion obtenido desde cotizacion-service")
public class CotizacionResumen {

    @Schema(description = "Id de la cotizacion", example = "10")
    private Long idCotizacion;

    @Schema(description = "Id del cliente asociado a la cotizacion", example = "5")
    private Long idCliente;

    @Schema(description = "Total de la cotizacion", example = "350000")
    private Integer total;

    @Schema(description = "Estado de la cotizacion", example = "APROBADA")
    private String estadoCotizacion;
}
