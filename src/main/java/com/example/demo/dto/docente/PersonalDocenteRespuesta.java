package com.example.demo.dto.docente;

import com.example.demo.dto.Recurso;
import com.example.demo.dto.Ref;
import java.util.List;

/**
 * Lo que devuelve la API para un docente. Las relaciones salen como
 * {@code {id, etiqueta}}.
 *
 * @param id Identificador del registro.
 * @param etiqueta Texto corto que identifica al registro.
 * @param nombre Nombre de pila.
 * @param apellido Apellido.
 * @param conocimientos Áreas de conocimiento que domina, elegidas del catálogo.
 * @param experiencia Descripción de la experiencia profesional.
 * @param trayectoria Años de trayectoria docente.
 * @param universidades Universidades en las que enseña.
 * @param recopilacion Recopilación que consulta.
 *
 * @author Matías López
 * @since 2026
 */
public record PersonalDocenteRespuesta(
        Long id,
        String etiqueta,
        String nombre,
        String apellido,
        List<Ref> conocimientos,
        String experiencia,
        int trayectoria,
        List<Ref> universidades,
        Ref recopilacion
) implements Recurso {
}
