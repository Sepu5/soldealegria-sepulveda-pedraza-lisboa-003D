package com.soldealegria.auth_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Credenciales para iniciar sesion")
public class LoginRequest {

    @NotBlank(message = "El correo es obligatorio.")
    @Email(message = "El correo debe tener un formato valido.")
    @Schema(description = "Correo registrado del usuario", example = "usuario@soldealegria.cl")
    private String correo;

    @NotBlank(message = "La password es obligatoria.")
    @Schema(description = "Password del usuario", example = "clave123")
    private String password;
}
