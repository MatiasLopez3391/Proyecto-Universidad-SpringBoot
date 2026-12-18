package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

/**
 * Representa una Universidad dentro del sistema académico.
 *
 * <p>Es la entidad raíz del dominio: agrupa al {@link PersonalDocente}
 * y a los {@link Estudiante} que pertenecen a ella.</p>
 *
 * <p><b>Relaciones:</b></p>
 * <ul>
 *   <li>{@code OneToMany} con {@link PersonalDocente}.</li>
 *   <li>{@code OneToMany} con {@link Estudiante}.</li>
 *   <li>{@code ManyToMany} con {@link Carrera}.</li>
 * </ul>
 *
 * <p>Las listas llevan {@code @JsonIgnore} para evitar recursión
 * infinita en la serialización JSON.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@Entity @Table(name = "universidad")
@Getter @Setter @NoArgsConstructor
public class Universidad extends Base {

    /** Nombre histórico o fundacional de la institución. */
    @NotBlank(message = "es obligatorio")
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String cunaDelConocimiento;

    /** Carreras que ofrece la universidad (catálogo compartido). */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "universidad_carrera",
        joinColumns = @JoinColumn(name = "universidad_id"),
        inverseJoinColumns = @JoinColumn(name = "carrera_id")
    )
    private List<Carrera> carreras;

    /** {@code true} si la universidad es de gestión pública; {@code false} si es privada. */
    private boolean esPublica;

    /** Docentes que pertenecen a esta universidad. */
    @BloqueaEliminacion(singular = "docente", plural = "docentes")
    @ManyToMany(mappedBy = "universidades", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<PersonalDocente> listaDocentes;

    /** Estudiantes matriculados en esta universidad. */
    @BloqueaEliminacion(singular = "estudiante", plural = "estudiantes")
    @OneToMany(mappedBy = "universidad", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Estudiante> listaEstudiantes;

    /** Regiones con las que interactúa la universidad. */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "universidad_region",
        joinColumns = @JoinColumn(name = "universidad_id"),
        inverseJoinColumns = @JoinColumn(name = "region_id")
    )
    private List<Region> regiones;

    /** Recolecciones de información que hizo la universidad. */
    @BloqueaEliminacion(singular = "recolección de información", plural = "recolecciones de información")
    @OneToMany(mappedBy = "universidad", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<RecoleccionDeInformacion> recolecciones;

    @Override
    public String getEtiqueta() {
        return cunaDelConocimiento;
    }
}
