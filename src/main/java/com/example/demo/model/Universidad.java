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
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Universidad extends Base {

    /** Nombre histórico o fundacional de la institución. */
    @NotBlank(message = "es obligatorio")
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String cunaDelConocimiento;

    /** Carreras que ofrece la universidad, separadas por coma. */
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String diferentesCarreras;

    /** Indica gestión privada. Valores: {@code "Sí"} / {@code "No"}. */
    @Pattern(regexp = "Sí|No", message = "debe ser \"Sí\" o \"No\"")
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String privada;

    /** Indica gestión pública. Valores: {@code "Sí"} / {@code "No"}. */
    @Pattern(regexp = "Sí|No", message = "debe ser \"Sí\" o \"No\"")
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String publica;

    /** Docentes que pertenecen a esta universidad. */
    @BloqueaEliminacion(singular = "docente", plural = "docentes")
    @OneToMany(mappedBy = "universidad", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<PersonalDocente> listaDocentes;

    /** Estudiantes matriculados en esta universidad. */
    @BloqueaEliminacion(singular = "estudiante", plural = "estudiantes")
    @OneToMany(mappedBy = "universidad", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Estudiante> listaEstudiantes;

    @Override
    public String getEtiqueta() {
        return cunaDelConocimiento;
    }
}
