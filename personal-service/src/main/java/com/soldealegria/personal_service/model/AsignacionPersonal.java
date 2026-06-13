package com.soldealegria.personal_service.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "asignacion_personal")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Asignación de un personal a un evento")
public class AsignacionPersonal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asignacion")
    @Schema(description = "Id de la asignación", example = "1")
    private Long idAsignacion;

    @Column(name = "id_evento", nullable = false)
    @Schema(description = "Id del evento (referencia a evento-service)", example = "1")
    private Long idEvento;

    @ManyToOne
    @JoinColumn(name = "id_personal")
    @Schema(description = "Personal asignado al evento")
    private Personal personal;

    @Column(name = "rol", length = 50)
    @Schema(description = "Rol del personal en el evento", example = "ANIMADOR_PRINCIPAL")
    private String rol;

    @Column(name = "estado", length = 30)
    @Schema(description = "Estado de la asignación", example = "ASIGNADO")
    private String estado;

    // Datos del evento traídos en vivo desde evento-service (no se guarda en la base)
    @Transient
    @Schema(description = "Datos del evento traídos desde evento-service (no se guarda en BD)")
    private Object datosEvento;

    @PrePersist
    @PreUpdate
    public void applyDefaults() {
        if (estado == null) {
            estado = "ASIGNADO";
        }
    }
}
