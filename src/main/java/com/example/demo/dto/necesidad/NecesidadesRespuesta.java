package com.example.demo.dto.necesidad;

import com.example.demo.dto.Recurso;
import com.example.demo.dto.Ref;
import java.util.List;

/**
 * Lo que devuelve la API para una necesidad. Las relaciones salen como
 * {@code {id, etiqueta}}.
 *
 * @param id Identificador del registro.
 * @param etiqueta Texto corto que identifica al registro.
 * @param definir Definición de la necesidad.
 * @param region Región que la tiene.
 * @param interfaces Interfaces de ingreso que la registran.
 *
 * @author Matías López
 * @since 2026
 */
public record NecesidadesRespuesta(
        Long id,
        String etiqueta,
        String definir,
        Ref region,
        List<Ref> interfaces
) implements Recurso {
}
