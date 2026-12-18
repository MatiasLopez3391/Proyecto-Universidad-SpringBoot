package com.example.demo.dto.ejecucion;

import com.example.demo.dto.Recurso;
import com.example.demo.dto.Ref;
import com.example.demo.model.AccionEjecucion;
import com.example.demo.model.EstadoEjecucion;
import java.util.List;

/**
 * Lo que devuelve la API para una ejecución de proyecto. Las relaciones salen como
 * {@code {id, etiqueta}}.
 *
 * @param id Identificador del registro.
 * @param etiqueta Texto corto que identifica al registro.
 * @param estado Estado actual. No se edita: cambia con las acciones (comenzar, pausar, reanudar,
 *        finalizar, cancelar); solo se acepta el valor que ya tiene, para poder reenviar lo que
 *        devolvió la API.
 * @param recursosDisponibles Recursos disponibles.
 * @param proyectoDeGrado Proyecto que ejecuta; obligatorio.
 * @param docentes Docentes que participan.
 * @param resultados Resultados de la ejecución: se cargan desde los resultados, no desde acá.
 * @param accionesDisponibles Acciones que el estado actual permite aplicar.
 *
 * @author Matías López
 * @since 2026
 */
public record EjecucionDelProyectoRespuesta(
        Long id,
        String etiqueta,
        EstadoEjecucion estado,
        int recursosDisponibles,
        Ref proyectoDeGrado,
        List<Ref> docentes,
        Ref resultados,
        List<AccionEjecucion> accionesDisponibles
) implements Recurso {
}
