package com.example.demo.dto.recoleccion;

import com.example.demo.dto.Recurso;
import com.example.demo.dto.Ref;

/**
 * Lo que devuelve la API para una recolección de información. Las relaciones salen como
 * {@code {id, etiqueta}}.
 *
 * @param id Identificador del registro.
 * @param etiqueta Texto corto que identifica al registro.
 * @param datosDeLosAfectados Datos de los afectados.
 * @param datosDeLosDirectamenteInteresados Datos de los directamente interesados.
 * @param universidad Universidad que la realizó.
 *
 * @author Matías López
 * @since 2026
 */
public record RecoleccionDeInformacionRespuesta(
        Long id,
        String etiqueta,
        String datosDeLosAfectados,
        String datosDeLosDirectamenteInteresados,
        Ref universidad
) implements Recurso {
}
