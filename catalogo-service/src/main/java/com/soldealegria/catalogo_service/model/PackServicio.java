package com.soldealegria.catalogo_service.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "pack_servicio", schema = "catalogo_schema")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PackServicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pack")
    private Long idPack;

    @Positive(message = "El id de la minuta debe ser mayor a cero.")
    @Column(name = "id_minuta", nullable = false)
    private Long idMinuta;

    @Positive(message = "El id de la tematica debe ser mayor a cero.")
    @Column(name = "id_tematica", nullable = false)
    private Long idTematica;

    @NotBlank(message = "El nombre es obligatorio.")
    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @Column(name = "descripcion", length = 255)
    private String descripcion;

    @PositiveOrZero(message = "El precio base debe ser mayor o igual a cero.")
    @Column(name = "precio_base", nullable = false)
    private Integer precioBase;

    @Column(name = "activo", nullable = false)
    private Boolean activo;

    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "id_minuta",
            referencedColumnName = "id_minuta",
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_pack_minuta"))
    private Minuta minuta;

    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "id_tematica",
            referencedColumnName = "id_tematica",
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_pack_tematica"))
    private Tematica tematica;

    @PrePersist
    @PreUpdate
    public void applyDefaults() {
        if (activo == null) {
            activo = Boolean.TRUE;
        }
    }
}
