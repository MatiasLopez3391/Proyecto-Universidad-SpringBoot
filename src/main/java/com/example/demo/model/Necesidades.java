package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

/**
 * Representa una Necesidad identificada en el contexto regional.
 *
 * <p>Surge de los {@link Problemas} detectados en una {@link Region}
 * y es relevada mediante {@link RecoleccionDeInformacion}.
 * Constituye la base sobre la cual se diseñan los proyectos de grado.</p>
 *
 * <p><b>Relaciones:</b></p>
 * <ul>
 *   <li>{@code ManyToOne} con {@link Region}.</li>
 *   <li>{@code ManyToOne} con {@link Problemas}.</li>
 *   <li>{@code ManyToOne} con {@link RecoleccionDeInformacion}.</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@Entity @Table(name = "necesidades")
@Getter @Setter @NoArgsConstructor
public class Necesidades extends Base {

    /** Descripción de la necesidad identificada. */
    @NotBlank(message = "es obligatorio")
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String definir;

    /** Región en la que se manifiesta esta necesidad. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "region_id")
    private Region region;

    /** Interfaces de ingreso por las que se registró la necesidad. */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "necesidad_interfaz",
        joinColumns = @JoinColumn(name = "necesidad_id"),
        inverseJoinColumns = @JoinColumn(name = "interfaz_id")
    )
    private List<InterfazIngresoInformacion> interfaces;

    @Override
    public String getEtiqueta() {
        return recortar(definir);
    }
}
