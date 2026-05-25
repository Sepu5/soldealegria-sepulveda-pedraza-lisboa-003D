package com.soldealegria.notificacion_service.dto;

import lombok.Data;

@Data
public class ClienteResumen {

    private Long idCliente;
    private String nombreCompleto;
    private String email;
}
