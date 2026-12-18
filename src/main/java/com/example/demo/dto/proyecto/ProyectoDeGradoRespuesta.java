package com.example.demo.dto.proyecto;

import com.example.demo.dto.Recurso;
import com.example.demo.dto.Ref;

/**
 * Lo que devuelve la API para un proyecto de grado. Las relaciones salen como
 * {@code {id, etiqueta}}.
 *
 * @param id Identificador del registro.
 * @param etiqueta Texto corto que identifica al registro.
 * @param titulo Título del proyecto.
 * @param alcance Alcance.
 * @param objetivo Objetivo.
 * @param costo Costo estimado.
 * @param planDeProyecto Plan de trabajo.
 * @param tiempoDeRealizacion Duración en meses.
 * @param viabilidad Viabilidad, de 1 a 10.
 * @param soluciones Solución que implementa (una solución pertenece a un solo proyecto).
 *
 * @author Matías López
 * @since 2026
 */
public record ProyectoDeGradoRespuesta(
        Long id,
        String etiqueta,
        String titulo,
        String alcance,
        String objetivo,
        int costo,
        String planDeProyecto,
        int tiempoDeRealizacion,
        int viabilidad,
        Ref soluciones
) implements Recurso {
}
