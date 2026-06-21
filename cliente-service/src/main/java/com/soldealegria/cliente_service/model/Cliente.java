package com.soldealegria.cliente_service.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cliente")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Datos de un cliente")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente")
    @Schema(description = "Id del cliente", example = "1")
    private Long idCliente;

    @NotBlank(message = "El nombre completo es obligatorio.")
    @Column(name = "nombre_completo", nullable = false, length = 150)
    @Schema(description = "Nombre completo del cliente", example = "Camila Rojas Soto", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombreCompleto;

    @NotBlank(message = "El email es obligatorio.")
    @Email(message = "El email debe tener un formato valido.")
    @Column(name = "email", nullable = false, unique = true, length = 150)
    @Schema(description = "Correo del cliente", example = "camila.rojas@email.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @Column(name = "telefono", length = 30)
    @Schema(description = "Teléfono de contacto", example = "+56911112222")
    private String telefono;

    @Column(name = "rut", length = 20)
    @Schema(description = "RUT del cliente", example = "18.765.432-1")
    private String rut;

    @Column(name = "comuna", length = 100)
    @Schema(description = "Comuna del cliente", example = "Maipú")
    private String comuna;

    @Column(name = "activo", nullable = false)
    @Schema(description = "Indica si el cliente está activo", example = "true")
    private Boolean activo;

    @PrePersist
    @PreUpdate
    public void applyDefaults() {
        if (activo == null) {
            activo = Boolean.TRUE;
        }
    }
}
