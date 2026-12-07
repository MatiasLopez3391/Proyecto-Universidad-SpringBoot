package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.List;

/**
 * Representa a un miembro del Personal Docente universitario.
 *
 * <p><b>Relaciones:</b></p>
 * <ul>
 *   <li>{@code ManyToOne} con {@link Universidad}.</li>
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
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class PersonalDocente extends Base {

    /** Nombre de pila del docente. */
    private String nombre;

    /** Apellido del docente. */
    private String apellido;

    /** Área o áreas de conocimiento del docente. */
    private String conocimiento;

    /** Descripción de la experiencia profesional. */
    private String experiencia;

    /**
     * Años de trayectoria docente.
     * Usado como indicador de experiencia acumulada.
     */
    private int trayectoria;

    /** Universidad a la que pertenece el docente. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "universidad_id")
    private Universidad universidad;

    /** Estudiantes que este docente guía o tutora. */
    @BloqueaEliminacion(singular = "estudiante", plural = "estudiantes")
    @OneToMany(mappedBy = "docente", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Estudiante> listaEstudiantes;

    /** Ejecuciones de proyectos en las que participa. */
    @BloqueaEliminacion(singular = "ejecución de proyecto", plural = "ejecuciones de proyecto")
    @ManyToMany(mappedBy = "docentes", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<EjecucionDelProyecto> ejecuciones;

    @Override
    public String getEtiqueta() {
        return nombre + " " + apellido;
    }
}
