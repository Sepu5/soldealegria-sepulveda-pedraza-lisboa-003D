package com.soldealegria.personal_service.model;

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
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "personal")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Datos de un integrante del personal")
public class Personal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_personal")
    @Schema(description = "Id del personal", example = "1")
    private Long idPersonal;

    @NotBlank(message = "El nombre completo es obligatorio.")
    @Column(name = "nombre_completo", nullable = false, length = 150)
    @Schema(description = "Nombre completo del personal", example = "Marcela Fuentes Diaz", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombreCompleto;

    @Email(message = "El email debe tener un formato valido.")
    @Column(name = "email", length = 150)
    @Schema(description = "Correo del personal", example = "marcela.fuentes@email.com")
    private String email;

    @Column(name = "telefono", length = 30)
    @Schema(description = "Teléfono de contacto", example = "+56933334444")
    private String telefono;

    @NotBlank(message = "El tipo de personal es obligatorio.")
    @Column(name = "tipo_personal", nullable = false, length = 50)
    @Schema(description = "Tipo de personal", example = "ANIMADOR", requiredMode = Schema.RequiredMode.REQUIRED)
    private String tipoPersonal;

    @PositiveOrZero(message = "La tarifa base debe ser mayor o igual a cero.")
    @Column(name = "tarifa_base", nullable = false)
    @Schema(description = "Tarifa base del personal", example = "45000")
    private Integer tarifaBase;

    @Column(name = "disponible", nullable = false)
    @Schema(description = "Indica si el personal está disponible", example = "true")
    private Boolean disponible;

    @Column(name = "activo", nullable = false)
    @Schema(description = "Indica si el personal está activo", example = "true")
    private Boolean activo;

    @PrePersist
    @PreUpdate
    public void applyDefaults() {
        if (disponible == null) {
            disponible = Boolean.TRUE;
        }
        if (activo == null) {
            activo = Boolean.TRUE;
        }
    }
}
