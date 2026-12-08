package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

/**
 * Representa la fase de Ejecución de un Proyecto de Grado.
 *
 * <p>Modela el trabajo concreto sobre un proyecto: participantes,
 * recursos y estado de avance. No puede existir sin un
 * {@link ProyectoDeGrado} asociado (composición).</p>
 *
 * <p><b>Relaciones:</b></p>
 * <ul>
 *   <li>{@code OneToOne} con {@link ProyectoDeGrado}.</li>
 *   <li>{@code ManyToMany} con {@link PersonalDocente}
 *       (tabla {@code ejecucion_docente}).</li>
 *   <li>{@code OneToMany} con {@link Estudiante}.</li>
 *   <li>{@code OneToOne} con {@link Resultados}.</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@Entity @Table(name = "ejecucion_del_proyecto")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class EjecucionDelProyecto extends Base {

    /**
     * Estado actual del proyecto. Se guarda y viaja en el JSON con el nombre
     * de la constante, por ejemplo {@code "EN_CURSO"}.
     */
    @NotNull(message = "es obligatorio")
    @Enumerated(EnumType.STRING)
    private EstadoEjecucion proyectoDeGradoTerminado;

    /** Cantidad de recursos disponibles para la ejecución. */
    @Min(value = 0, message = "no pueden ser negativos")
    private int recursosDisponibles;

    /** Proyecto de grado al que pertenece esta ejecución. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proyecto_de_grado_id")
    private ProyectoDeGrado proyectoDeGrado;

    /** Docentes que participan activamente en esta ejecución. */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "ejecucion_docente",
        joinColumns = @JoinColumn(name = "ejecucion_id"),
        inverseJoinColumns = @JoinColumn(name = "docente_id")
    )
    private List<PersonalDocente> docentes;

    /** Estudiantes que participan en esta ejecución. */
    @BloqueaEliminacion(singular = "estudiante", plural = "estudiantes")
    @OneToMany(mappedBy = "ejecucion", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Estudiante> estudiantes;

    /** Resultados generados al avanzar o finalizar la ejecución. */
    @Composicion("resultado")
    // Lado inverso: se modifica desde la otra entidad.
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @OneToOne(mappedBy = "ejecucion", cascade = CascadeType.REMOVE)
    private Resultados resultados;

    @Override
    public String getEtiqueta() {
        return proyectoDeGrado != null
                ? "Ejecución de: " + recortar(proyectoDeGrado.getTitulo())
                : "Ejecución " + getId();
    }
}
