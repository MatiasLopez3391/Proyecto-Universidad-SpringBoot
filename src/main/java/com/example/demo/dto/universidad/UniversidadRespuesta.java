package com.example.demo.dto.universidad;

import com.example.demo.dto.Recurso;
import com.example.demo.dto.Ref;
import java.util.List;

/**
 * Lo que devuelve la API para una universidad. Las relaciones salen como
 * {@code {id, etiqueta}}.
 *
 * @param id Identificador del registro.
 * @param etiqueta Texto corto que identifica al registro.
 * @param cunaDelConocimiento Nombre histórico o fundacional de la institución.
 * @param esPublica true si es de gestión pública; false si es privada.
 * @param carreras Carreras que ofrece, elegidas del catálogo.
 * @param regiones Regiones con las que interactúa.
 *
 * @author Matías López
 * @since 2026
 */
public record UniversidadRespuesta(
        Long id,
        String etiqueta,
        String cunaDelConocimiento,
        boolean esPublica,
        List<Ref> carreras,
        List<Ref> regiones
) implements Recurso {
}
