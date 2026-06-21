package com.soldealegria.agenda_service.model;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "agenda")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Agenda de eventos")
public class Agenda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_agenda")
    @Schema(description = "Id de la agenda", example = "1")
    private Long idAgenda;

    @NotNull(message = "La fecha del evento es obligatoria.")
    @Column(name = "fecha_evento", nullable = false)
    @Schema(description = "Fecha del evento", example = "2026-06-20", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate fechaEvento;

    @NotBlank(message = "La descripcion es obligatoria.")
    @Column(name = "descripcion", nullable = false, length = 255)
    @Schema(description = "Descripcion del evento", example = "Cumpleaños infantil", requiredMode = Schema.RequiredMode.REQUIRED)
    private String descripcion;

    @NotBlank(message = "El estado es obligatorio.")
    @Column(name = "estado", nullable = false, length = 50)
    @Schema(description = "Estado de la agenda", example = "Pendiente", requiredMode = Schema.RequiredMode.REQUIRED)
    private String estado;
}