package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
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
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ProyectoDeGrado extends Base {

    /** Título oficial del proyecto de grado. */
    private String titulo;

    /** Alcance del proyecto: qué abarca y qué no. */
    private String alcance;

    /** Objetivo principal que el proyecto busca alcanzar. */
    private String objetivo;

    /** Costo estimado en pesos argentinos. */
    private int costo;

    /** Plan de trabajo con fases y etapas. */
    private String planDeProyecto;

    /** Duración estimada expresada en meses. */
    private int tiempoDeRealizacion;

    /**
     * Viabilidad estimada en escala del 1 al 10.
     * Un valor de 7 o superior se considera apto para ejecución.
     */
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
    @OneToOne
    @JoinColumn(name = "soluciones_id")
    private Soluciones soluciones;

    @Override
    public String getEtiqueta() {
        return titulo;
    }
}
