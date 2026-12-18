package com.example.demo.dto.conocimiento;

import com.example.demo.dto.Recurso;

/**
 * Lo que devuelve la API para un conocimiento del catálogo. Las relaciones salen como
 * {@code {id, etiqueta}}.
 *
 * @param id Identificador del registro.
 * @param etiqueta Texto corto que identifica al registro.
 * @param nombre Nombre, único sin distinguir mayúsculas.
 *
 * @author Matías López
 * @since 2026
 */
public record ConocimientoRespuesta(
        Long id,
        String etiqueta,
        String nombre
) implements Recurso {
}
