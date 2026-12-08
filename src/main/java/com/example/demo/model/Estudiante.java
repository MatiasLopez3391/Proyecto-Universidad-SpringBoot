package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Representa un Estudiante matriculado en el sistema universitario.
 *
 * <p><b>Relaciones:</b></p>
 * <ul>
 *   <li>{@code ManyToOne} con {@link Universidad}.</li>
 *   <li>{@code ManyToOne} con {@link PersonalDocente} (tutor).</li>
 *   <li>{@code ManyToOne} con {@link ProyectoDeGrado}.</li>
 *   <li>{@code ManyToOne} con {@link EjecucionDelProyecto}.</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@Entity @Table(name = "estudiante")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Estudiante extends Base {

    /** Nombre de pila del estudiante. */
    @NotBlank(message = "es obligatorio")
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String nombre;

    /** Apellido del estudiante. */
    @NotBlank(message = "es obligatorio")
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String apellido;

    /**
     * Indica si el estudiante aspira a obtener un grado universitario.
     * {@code 1} = sí aspira, {@code 0} = no aspira.
     */
    @Min(value = 0, message = "debe ser 0 (no) o 1 (sí)")
    @Max(value = 1, message = "debe ser 0 (no) o 1 (sí)")
    private int aspiranteAGrado;

    /** Universidad en la que está matriculado. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "universidad_id")
    private Universidad universidad;

    /** Docente que guía o tutora al estudiante. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "docente_id")
    private PersonalDocente docente;

    /** Proyecto de grado en el que trabaja. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proyecto_id")
    private ProyectoDeGrado proyectoDeGrado;

    /** Ejecución del proyecto en la que participa. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ejecucion_id")
    private EjecucionDelProyecto ejecucion;

    @Override
    public String getEtiqueta() {
        return nombre + " " + apellido;
    }
}
