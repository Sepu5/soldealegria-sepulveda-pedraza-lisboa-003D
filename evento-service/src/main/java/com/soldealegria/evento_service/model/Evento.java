package com.soldealegria.evento_service.model;

import java.time.LocalDate;
import java.time.LocalTime;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "evento")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Evento contratado por un cliente")
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evento")
    @Schema(description = "Id del evento", example = "1")
    private Long idEvento;

    @NotNull(message = "El cliente asociado es obligatorio.")
    @Positive(message = "El id del cliente debe ser mayor a cero.")
    @Column(name = "id_cliente", nullable = false)
    @Schema(description = "Id del cliente asociado", example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long idCliente;

    @NotNull(message = "El pack asociado es obligatorio.")
    @Positive(message = "El id del pack debe ser mayor a cero.")
    @Column(name = "id_pack", nullable = false)
    @Schema(description = "Id del pack contratado", example = "2",requiredMode = Schema.RequiredMode.REQUIRED)
    private Long idPack;

    @NotNull(message = "La fecha del evento es obligatoria.")
    @Column(name = "fecha_evento", nullable = false)
    @Schema(description = "Fecha programada para el evento", example = "2026-07-15", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate fechaEvento;

    @NotNull(message = "La hora de inicio es obligatoria.")
    @Column(name = "hora_inicio", nullable = false)
    @Schema(description = "Hora de inicio del evento", example = "14:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalTime horaInicio;

    @NotNull(message = "La duracion en horas es obligatoria.")
    @Positive(message = "La duracion en horas debe ser mayor a cero.")
    @Column(name = "duracion_horas", nullable = false)
    @Schema(description = "Duracion del evento en horas", example = "4", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer duracionHoras;

    @NotBlank(message = "La direccion es obligatoria.")
    @Column(name = "direccion", nullable = false, length = 200)
    @Schema(description = "Direccion donde se realizara el evento", example = "Av. Libertador Bernardo O'Higgins 1234", requiredMode = Schema.RequiredMode.REQUIRED)
    private String direccion;

    @NotBlank(message = "La comuna es obligatoria.")
    @Column(name = "comuna", nullable = false, length = 100)
    @Schema(description = "Comuna donde se realizara el evento", example = "Santiago", requiredMode = Schema.RequiredMode.REQUIRED)
    private String comuna;

    @PositiveOrZero(message = "La cantidad de adultos debe ser mayor o igual a cero.")
    @Column(name = "cantidad_adultos", nullable = false)
    @Schema(description = "Cantidad de adultos asistentes", example = "20")
    private Integer cantidadAdultos;

    @PositiveOrZero(message = "La cantidad de ninos debe ser mayor o igual a cero.")
    @Column(name = "cantidad_ninos", nullable = false)
    @Schema(description = "Cantidad de niños asistentes", example = "15")
    private Integer cantidadNinos;

    @Column(name = "restricciones_alimentarias", length = 255)
    @Schema(description = "Restricciones alimentarias informadas por el cliente",  example = "Sin gluten, vegetariano")
    private String restriccionesAlimentarias;

    @Column(name = "estado_evento", nullable = false, length = 50)
    @Schema(description = "Estado actual del evento", example = "PENDIENTE")
    private String estadoEvento;

    @PrePersist
    @PreUpdate
    public void applyDefaults() {

        if (cantidadAdultos == null) {
            cantidadAdultos = 0;
        }

        if (cantidadNinos == null) {
            cantidadNinos = 0;
        }

        if (estadoEvento == null || estadoEvento.isBlank()) {
            estadoEvento = "PENDIENTE";
        }
    }
}