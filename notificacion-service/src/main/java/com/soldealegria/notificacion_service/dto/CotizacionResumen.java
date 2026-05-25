package com.soldealegria.notificacion_service.dto;

import lombok.Data;

@Data
public class CotizacionResumen {

    private Long idCotizacion;
    private Long idCliente;
    private Integer total;
    private String estadoCotizacion;
}
