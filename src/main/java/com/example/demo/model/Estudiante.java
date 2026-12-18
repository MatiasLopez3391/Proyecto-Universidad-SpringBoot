package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

/**
 * Representa un Estudiante matriculado en el sistema universitario.
 *
 * <p><b>Relaciones:</b></p>
 * <ul>
 *   <li>{@code ManyToOne} con {@link Universidad}.</li>
 *   <li>{@code ManyToOne} con {@link PersonalDocente} (tutor).</li>
 *   <li>{@code ManyToOne} con {@link ProyectoDeGrado}.</li>
 *   <li>{@code ManyToMany} con {@link Soluciones}
 *       (tabla intermedia {@code estudiante_solucion}).</li>
 * </ul>
 *
 * <p>La ejecución del estudiante no se guarda: es la de su proyecto
 * ({@link #getEjecucion()}). Guardarla repetía un dato que el proyecto ya
 * determina (dependencia transitiva, tercera forma normal).</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@Entity @Table(name = "estudiante")
@Getter @Setter @NoArgsConstructor
public class Estudiante extends Base {

    /** Nombre de pila del estudiante. */
    @NotBlank(message = "es obligatorio")
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String nombre;

    /** Apellido del estudiante. */
    @NotBlank(message = "es obligatorio")
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String apellido;

    /** Indica si el estudiante aspira a obtener un grado universitario. */
    private boolean aspiranteAGrado;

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


    /** Soluciones que piensa el estudiante. */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "estudiante_solucion",
        joinColumns = @JoinColumn(name = "estudiante_id"),
        inverseJoinColumns = @JoinColumn(name = "solucion_id")
    )
    private List<Soluciones> soluciones;

    /**
     * Ejecución del proyecto del estudiante, obtenida de su proyecto.
     *
     * <p>No se guarda en la base: la API la devuelve como dato de solo
     * lectura y, si llega en un pedido, se ignora.</p>
     *
     * @return la ejecución del proyecto, o {@code null} si el estudiante no
     *         tiene proyecto o el proyecto todavía no se ejecuta
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public EjecucionDelProyecto getEjecucion() {
        return proyectoDeGrado != null ? proyectoDeGrado.getEjecucion() : null;
    }

    @Override
    public String getEtiqueta() {
        return nombre + " " + apellido;
    }
}
