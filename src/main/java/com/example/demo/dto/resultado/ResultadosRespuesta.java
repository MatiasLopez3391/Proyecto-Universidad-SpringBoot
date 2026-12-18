package com.example.demo.dto.resultado;

import com.example.demo.dto.Recurso;
import com.example.demo.dto.Ref;

/**
 * Lo que devuelve la API para los resultados de una ejecución. Las relaciones salen como
 * {@code {id, etiqueta}}.
 *
 * @param id Identificador del registro.
 * @param etiqueta Texto corto que identifica al registro.
 * @param implementacionFinalizada Descripción de la implementación terminada.
 * @param efectosPositivosYNegativos Efectos observados, de 1 a 10.
 * @param medidasDeSatisfaccionDeDiferentesAspectos Satisfacción medida, de 1 a 10.
 * @param ejecucion Ejecución que los produjo; obligatoria.
 *
 * @author Matías López
 * @since 2026
 */
public record ResultadosRespuesta(
        Long id,
        String etiqueta,
        String implementacionFinalizada,
        int efectosPositivosYNegativos,
        int medidasDeSatisfaccionDeDiferentesAspectos,
        Ref ejecucion
) implements Recurso {
}
