package com.soldealegria.notificacion_service.model;

import java.time.LocalDateTime;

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
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_notificacion")
    private Long idNotificacion;

    @Positive(message = "El id de la cotizacion debe ser mayor a cero.")
    @Column(name = "id_cotizacion")
    private Long idCotizacion;

    @Positive(message = "El id del cliente debe ser mayor a cero.")
    @Column(name = "id_cliente")
    private Long idCliente;

    @NotBlank(message = "El destinatario es obligatorio.")
    @Email(message = "El destinatario debe tener formato de email valido.")
    @Column(name = "destinatario", nullable = false, length = 150)
    private String destinatario;

    @NotBlank(message = "El mensaje es obligatorio.")
    @Column(name = "mensaje", nullable = false, length = 255)
    private String mensaje;

    @Column(name = "estado", nullable = false, length = 50)
    private String estado;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_envio")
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
