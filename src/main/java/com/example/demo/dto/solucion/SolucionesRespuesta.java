package com.example.demo.dto.solucion;

import com.example.demo.dto.Recurso;
import com.example.demo.dto.Ref;

/**
 * Lo que devuelve la API para una solución. Las relaciones salen como
 * {@code {id, etiqueta}}.
 *
 * @param id Identificador del registro.
 * @param etiqueta Texto corto que identifica al registro.
 * @param alternativas Descripción de las alternativas propuestas.
 * @param proyectoDeGrado Proyecto que implementa la solución: se elige desde el proyecto.
 *
 * @author Matías López
 * @since 2026
 */
public record SolucionesRespuesta(
        Long id,
        String etiqueta,
        String alternativas,
        Ref proyectoDeGrado
) implements Recurso {
}
