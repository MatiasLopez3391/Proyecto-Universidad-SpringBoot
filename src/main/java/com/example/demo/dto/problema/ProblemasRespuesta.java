package com.example.demo.dto.problema;

import com.example.demo.dto.Recurso;
import com.example.demo.dto.Ref;
import java.util.List;

/**
 * Lo que devuelve la API para un problema. Las relaciones salen como
 * {@code {id, etiqueta}}.
 *
 * @param id Identificador del registro.
 * @param etiqueta Texto corto que identifica al registro.
 * @param definir Definición del problema.
 * @param region Región que lo presenta.
 * @param interfaces Interfaces de ingreso que lo relevan.
 *
 * @author Matías López
 * @since 2026
 */
public record ProblemasRespuesta(
        Long id,
        String etiqueta,
        String definir,
        Ref region,
        List<Ref> interfaces
) implements Recurso {
}
