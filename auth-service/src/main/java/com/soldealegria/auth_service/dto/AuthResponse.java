package com.soldealegria.auth_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Respuesta entregada cuando el login es correcto")
public class AuthResponse {

    @Schema(description = "Token JWT generado para el usuario")
    private String token;

    @Schema(description = "Tipo de token utilizado", example = "Bearer")
    private String tipoToken;

    @Schema(description = "Correo del usuario autenticado", example = "usuario@soldealegria.cl")
    private String correo;

    @Schema(description = "Rol asociado al usuario", example = "ADMIN")
    private String rol;
}
