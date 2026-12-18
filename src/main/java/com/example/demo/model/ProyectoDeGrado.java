package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

/**
 * Representa un Proyecto de Grado dentro del sistema académico.
 *
 * <p><b>Relaciones:</b></p>
 * <ul>
 *   <li>{@code OneToMany} con {@link Estudiante}.</li>
 *   <li>{@code OneToOne} con {@link EjecucionDelProyecto} (composición).</li>
 *   <li>{@code OneToOne} con {@link Soluciones}.</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@Entity @Table(name = "proyecto_de_grado")
@Getter @Setter @NoArgsConstructor
public class ProyectoDeGrado extends Base {

    /** Título oficial del proyecto de grado. */
    @NotBlank(message = "es obligatorio")
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String titulo;

    /** Alcance del proyecto: qué abarca y qué no. */
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String alcance;

    /** Objetivo principal que el proyecto busca alcanzar. */
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String objetivo;

    /** Costo estimado en pesos argentinos. */
    @Min(value = 0, message = "no puede ser negativo")
    private int costo;

    /** Plan de trabajo con fases y etapas. */
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String planDeProyecto;

    /** Duración estimada expresada en meses. */
    @Min(value = 1, message = "debe ser de al menos 1 mes")
    private int tiempoDeRealizacion;

    /**
     * Viabilidad estimada en escala del 1 al 10.
     * Un valor de 7 o superior se considera apto para ejecución.
     */
    @Min(value = 1, message = "debe estar entre 1 y 10")
    @Max(value = 10, message = "debe estar entre 1 y 10")
    private int viabilidad;

    /** Estudiantes que trabajan en este proyecto. */
    @BloqueaEliminacion(singular = "estudiante", plural = "estudiantes")
    @OneToMany(mappedBy = "proyectoDeGrado", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Estudiante> listaEstudiantes;

    /** Ejecución concreta asociada a este proyecto. */
    @Composicion("ejecución del proyecto")
    @OneToOne(mappedBy = "proyectoDeGrado", cascade = CascadeType.REMOVE)
    @JsonIgnore
    private EjecucionDelProyecto ejecucion;

    /** Solución propuesta por el proyecto. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "soluciones_id")
    private Soluciones soluciones;

    @Override
    public String getEtiqueta() {
        return titulo;
    }
}
