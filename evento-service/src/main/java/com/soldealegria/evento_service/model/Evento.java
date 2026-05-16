package com.soldealegria.evento_service.model;

import java.time.LocalDate;
import java.time.LocalTime;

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
@Table(name = "evento", schema = "evento_schema")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evento")
    private Long idEvento;

    @NotNull(message = "El cliente asociado es obligatorio.")
    @Positive(message = "El id del cliente debe ser mayor a cero.")
    @Column(name = "id_cliente", nullable = false)
    private Long idCliente;

    @NotNull(message = "El pack asociado es obligatorio.")
    @Positive(message = "El id del pack debe ser mayor a cero.")
    @Column(name = "id_pack", nullable = false)
    private Long idPack;

    @NotNull(message = "La fecha del evento es obligatoria.")
    @Column(name = "fecha_evento", nullable = false)
    private LocalDate fechaEvento;

    @NotNull(message = "La hora de inicio es obligatoria.")
    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @NotNull(message = "La duracion en horas es obligatoria.")
    @Positive(message = "La duracion en horas debe ser mayor a cero.")
    @Column(name = "duracion_horas", nullable = false)
    private Integer duracionHoras;

    @NotBlank(message = "La direccion es obligatoria.")
    @Column(name = "direccion", nullable = false, length = 200)
    private String direccion;

    @NotBlank(message = "La comuna es obligatoria.")
    @Column(name = "comuna", nullable = false, length = 100)
    private String comuna;

    @PositiveOrZero(message = "La cantidad de adultos debe ser mayor o igual a cero.")
    @Column(name = "cantidad_adultos", nullable = false)
    private Integer cantidadAdultos;

    @PositiveOrZero(message = "La cantidad de ninos debe ser mayor o igual a cero.")
    @Column(name = "cantidad_ninos", nullable = false)
    private Integer cantidadNinos;

    @Column(name = "restricciones_alimentarias", length = 255)
    private String restriccionesAlimentarias;

    @Column(name = "estado_evento", nullable = false, length = 50)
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
