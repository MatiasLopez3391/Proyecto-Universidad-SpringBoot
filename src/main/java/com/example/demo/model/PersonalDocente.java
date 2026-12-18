package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

/**
 * Representa a un miembro del Personal Docente universitario.
 *
 * <p><b>Relaciones:</b></p>
 * <ul>
 *   <li>{@code ManyToMany} con {@link Universidad}
 *       (tabla intermedia {@code docente_universidad}).</li>
 *   <li>{@code ManyToMany} con {@link Conocimiento}
 *       (tabla intermedia {@code docente_conocimiento}).</li>
 *   <li>{@code ManyToOne} con {@link Recopilacion}.</li>
 *   <li>{@code OneToMany} con {@link Estudiante} (tutoría).</li>
 *   <li>{@code ManyToMany} con {@link EjecucionDelProyecto}
 *       (tabla intermedia {@code ejecucion_docente}).</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@Entity @Table(name = "personal_docente")
@Getter @Setter @NoArgsConstructor
public class PersonalDocente extends Base {

    /** Nombre de pila del docente. */
    private String nombre;

    /** Apellido del docente. */
    private String apellido;

    /** Áreas de conocimiento que domina el docente (catálogo compartido). */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "docente_conocimiento",
        joinColumns = @JoinColumn(name = "docente_id"),
        inverseJoinColumns = @JoinColumn(name = "conocimiento_id")
    )
    private List<Conocimiento> conocimientos;

    /** Descripción de la experiencia profesional. */
    private String experiencia;

    /**
     * Años de trayectoria docente.
     * Usado como indicador de experiencia acumulada.
     */
    private int trayectoria;

    /** Universidad a la que pertenece el docente. */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "docente_universidad",
        joinColumns = @JoinColumn(name = "docente_id"),
        inverseJoinColumns = @JoinColumn(name = "universidad_id")
    )
    private List<Universidad> universidades;

    /** Recopilación en la que participa el docente, si participa en alguna. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recopilacion_id")
    private Recopilacion recopilacion;

    /** Estudiantes que este docente guía o tutora. */
    @BloqueaEliminacion(singular = "estudiante", plural = "estudiantes")
    @OneToMany(mappedBy = "docente", fetch = FetchType.LAZY)
    private List<Estudiante> listaEstudiantes;

    /** Ejecuciones de proyectos en las que participa. */
    @BloqueaEliminacion(singular = "ejecución de proyecto", plural = "ejecuciones de proyecto")
    @ManyToMany(mappedBy = "docentes", fetch = FetchType.LAZY)
    private List<EjecucionDelProyecto> ejecuciones;

    @Override
    public String getEtiqueta() {
        return nombre + " " + apellido;
    }
}
