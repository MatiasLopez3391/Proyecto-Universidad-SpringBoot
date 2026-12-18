package com.example.demo.dto.estudiante;

import com.example.demo.dto.Recurso;
import com.example.demo.dto.Ref;
import java.util.List;

/**
 * Lo que devuelve la API para un estudiante. Las relaciones salen como
 * {@code {id, etiqueta}}.
 *
 * @param id Identificador del registro.
 * @param etiqueta Texto corto que identifica al registro.
 * @param nombre Nombre de pila.
 * @param apellido Apellido.
 * @param aspiranteAGrado true si aspira a graduarse.
 * @param universidad Universidad en la que estudia.
 * @param docente Docente que lo tutora.
 * @param proyectoDeGrado Proyecto de grado que realiza.
 * @param soluciones Soluciones que propone.
 * @param ejecucion Ejecución de su proyecto: se obtiene del proyecto, no se edita.
 *
 * @author Matías López
 * @since 2026
 */
public record EstudianteRespuesta(
        Long id,
        String etiqueta,
        String nombre,
        String apellido,
        boolean aspiranteAGrado,
        Ref universidad,
        Ref docente,
        Ref proyectoDeGrado,
        List<Ref> soluciones,
        Ref ejecucion
) implements Recurso {
}
