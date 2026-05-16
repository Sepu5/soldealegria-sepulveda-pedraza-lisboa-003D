package com.soldealegria.personal_service.model;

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
@Table(name = "personal", schema = "personal_schema")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Personal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_personal")
    private Long idPersonal;

    @NotBlank(message = "El nombre completo es obligatorio.")
    @Column(name = "nombre_completo", nullable = false, length = 150)
    private String nombreCompleto;

    @Email(message = "El email debe tener un formato valido.")
    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "telefono", length = 30)
    private String telefono;

    @NotBlank(message = "El tipo de personal es obligatorio.")
    @Column(name = "tipo_personal", nullable = false, length = 50)
    private String tipoPersonal;

    @PositiveOrZero(message = "La tarifa base debe ser mayor o igual a cero.")
    @Column(name = "tarifa_base", nullable = false)
    private Integer tarifaBase;

    @Column(name = "disponible", nullable = false)
    private Boolean disponible;

    @Column(name = "activo", nullable = false)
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
