package com.soldealegria.auth_service.model;


import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "usuario")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Usuario registrado en el servicio de autenticacion")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador unico del usuario", example = "1")
    private Long idUsuario;

    @NotBlank(message = "El nombre es obligatorio.")
    @Column(nullable = false)
    @Schema(description = "Nombre del usuario", example = "Leandro")
    private String nombre;

    @NotBlank(message = "El correo es obligatorio.")
    @Email(message = "El correo debe tener un formato valido.")
    @Column(nullable = false, unique = true)
    @Schema(description = "Correo utilizado para iniciar sesion", example = "usuario@soldealegria.cl")
    private String correo;

    @NotBlank(message = "La password es obligatoria.")
    @Column(nullable = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Schema(description = "Password del usuario. Se almacena encriptada", example = "clave123",
            accessMode = Schema.AccessMode.WRITE_ONLY)
    private String password;

    @Column(nullable = false)
    @Schema(description = "Rol asignado al usuario", example = "ADMIN")
    private String rol;

    @PrePersist
    @PreUpdate
    public void applyDefaults() {
        if (rol == null || rol.isBlank()) {
            rol = "CLIENTE";
        }
    }
}
