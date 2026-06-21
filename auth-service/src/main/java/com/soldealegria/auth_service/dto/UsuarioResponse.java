package com.soldealegria.auth_service.dto;

import com.soldealegria.auth_service.model.Usuario;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Datos visibles de un usuario")
public class UsuarioResponse {

    @Schema(description = "Identificador unico del usuario", example = "1")
    private Long idUsuario;

    @Schema(description = "Nombre del usuario", example = "Leandro")
    private String nombre;

    @Schema(description = "Correo del usuario", example = "usuario@soldealegria.cl")
    private String correo;

    @Schema(description = "Rol asignado al usuario", example = "ADMIN")
    private String rol;

    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getIdUsuario(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRol());
    }
}
