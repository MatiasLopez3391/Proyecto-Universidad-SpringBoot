package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

/**
 * Representa un Problema identificado en una Región.
 *
 * <p>Los problemas son situaciones negativas detectadas en el contexto
 * social que dan origen a las {@link Necesidades} que los proyectos
 * universitarios buscan atender.</p>
 *
 * <p><b>Relaciones:</b></p>
 * <ul>
 *   <li>{@code ManyToOne} con {@link Region}.</li>
 *   <li>{@code OneToMany} con {@link Necesidades}.</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@Entity @Table(name = "problemas")
@Getter @Setter @NoArgsConstructor
public class Problemas extends Base {

    /** Descripción detallada del problema identificado. */
    @NotBlank(message = "es obligatorio")
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String definir;

    /** Región en la que se manifiesta este problema. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "region_id")
    private Region region;


    /** Interfaces de ingreso por las que se registró el problema. */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "problema_interfaz",
        joinColumns = @JoinColumn(name = "problema_id"),
        inverseJoinColumns = @JoinColumn(name = "interfaz_id")
    )
    private List<InterfazIngresoInformacion> interfaces;

    @Override
    public String getEtiqueta() {
        return recortar(definir);
    }
}
