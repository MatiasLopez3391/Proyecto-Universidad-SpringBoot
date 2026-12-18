package com.example.demo.dto.recopilacion;

import com.example.demo.dto.Recurso;
import com.example.demo.dto.Ref;

/**
 * Lo que devuelve la API para una recopilación. Las relaciones salen como
 * {@code {id, etiqueta}}.
 *
 * @param id Identificador del registro.
 * @param etiqueta Texto corto que identifica al registro.
 * @param datosMayorFavorabilidad Datos de mayor favorabilidad.
 * @param datosMayorUrgencia Datos de mayor urgencia.
 * @param recoleccion Recolección que resume (una recolección tiene una sola recopilación).
 *
 * @author Matías López
 * @since 2026
 */
public record RecopilacionRespuesta(
        Long id,
        String etiqueta,
        String datosMayorFavorabilidad,
        String datosMayorUrgencia,
        Ref recoleccion
) implements Recurso {
}
