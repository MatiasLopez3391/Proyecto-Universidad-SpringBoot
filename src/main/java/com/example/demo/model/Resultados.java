package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Representa los Resultados obtenidos tras la ejecución de un proyecto.
 *
 * <p>Consolida el grado de implementación, los efectos observados
 * y los niveles de satisfacción medidos en distintos aspectos.</p>
 *
 * <p><b>Relaciones:</b></p>
 * <ul>
 *   <li>{@code OneToOne} con {@link Soluciones}.</li>
 *   <li>{@code OneToOne} con {@link EjecucionDelProyecto}.</li>
 * </ul>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 */
@Entity @Table(name = "resultados")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Resultados extends Base {

    /**
     * Estado de implementación de la solución.
     * Ejemplo: {@code "Completa"}, {@code "Parcial - módulos completados"}.
     */
    @NotBlank(message = "es obligatorio")
    @Size(max = 255, message = "admite como máximo 255 caracteres")
    private String implementacionFinalizada;

    /**
     * Puntuación que resume los efectos positivos y negativos observados.
     * Escala del 1 al 10.
     */
    @Min(value = 1, message = "debe estar entre 1 y 10")
    @Max(value = 10, message = "debe estar entre 1 y 10")
    private int efectosPositivosYNegativos;

    /**
     * Puntuación de satisfacción medida en distintos aspectos del proyecto.
     * Escala del 1 al 10.
     */
    @Min(value = 1, message = "debe estar entre 1 y 10")
    @Max(value = 10, message = "debe estar entre 1 y 10")
    private int medidasDeSatisfaccionDeDiferentesAspectos;

    /** Solución a la que corresponden estos resultados. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "soluciones_id")
    private Soluciones soluciones;

    /** Ejecución del proyecto de la que emergen estos resultados. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ejecucion_id")
    private EjecucionDelProyecto ejecucion;

    @Override
    public String getEtiqueta() {
        return recortar(implementacionFinalizada);
    }
}
