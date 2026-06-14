package com.soldealegria.notificacion_service.model;

import java.time.LocalDateTime;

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
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "notificacion")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Datos de una notificacion")
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_notificacion")
    @Schema(description = "Id de la notificacion", example = "1")
    private Long idNotificacion;

    @Positive(message = "El id de la cotizacion debe ser mayor a cero.")
    @Column(name = "id_cotizacion")
    @Schema(description = "Id de la cotizacion asociada", example = "10")
    private Long idCotizacion;

    @Positive(message = "El id del cliente debe ser mayor a cero.")
    @Column(name = "id_cliente")
    @Schema(description = "Id del cliente destinatario", example = "5")
    private Long idCliente;

    @NotBlank(message = "El destinatario es obligatorio.")
    @Email(message = "El destinatario debe tener formato de email valido.")
    @Column(name = "destinatario", nullable = false, length = 150)
    @Schema(description = "Correo del destinatario", example = "camila.rojas@email.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String destinatario;

    @NotBlank(message = "El mensaje es obligatorio.")
    @Column(name = "mensaje", nullable = false, length = 255)
    @Schema(description = "Contenido del mensaje", example = "Su cotizacion fue aprobada.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String mensaje;

    @Column(name = "estado", nullable = false, length = 50)
    @Schema(description = "Estado de la notificacion", example = "PENDIENTE")
    private String estado;

    @Column(name = "fecha_creacion", nullable = false)
    @Schema(description = "Fecha de creacion de la notificacion", example = "2026-06-14T10:30:00")
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_envio")
    @Schema(description = "Fecha en que se envio la notificacion", example = "2026-06-14T11:00:00")
    private LocalDateTime fechaEnvio;

    @PrePersist
    @PreUpdate
    public void applyDefaults() {
        if (estado == null || estado.isBlank()) {
            estado = "PENDIENTE";
        }
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }
}
