package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

/**
 * Representa las Soluciones propuestas por un Proyecto de Grado.
 *
 * <p><b>Relaciones:</b></p>
 * <ul>
 *   <li>{@code OneToOne} con {@link ProyectoDeGrado} (lado inverso).</li>
 *   <li>{@code OneToOne} con {@link Resultados} (lado inverso).</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@Entity @Table(name = "soluciones")
@Getter @Setter @NoArgsConstructor
public class Soluciones extends Base {

    /**
     * Descripción de las alternativas de solución propuestas.
     * Puede incluir una o varias opciones en texto libre.
     */
    private String alternativas;

    /** Proyecto de grado que define esta solución. */
    @BloqueaEliminacion(singular = "proyecto de grado")
    @OneToOne(mappedBy = "soluciones")
    private ProyectoDeGrado proyectoDeGrado;

    /** Estudiantes que pensaron esta solución. */
    @BloqueaEliminacion(singular = "estudiante", plural = "estudiantes")
    @ManyToMany(mappedBy = "soluciones", fetch = FetchType.LAZY)
    private List<Estudiante> estudiantes;

    @Override
    public String getEtiqueta() {
        return recortar(alternativas);
    }
}
