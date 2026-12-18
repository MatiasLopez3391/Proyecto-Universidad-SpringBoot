package com.example.demo.dto;

/**
 * Referencia a un registro relacionado, tal como la devuelve la API:
 * {@code {"id": 1, "etiqueta": "UNCuyo"}}.
 *
 * <p>Permite mostrar con quién está relacionado un registro sin incluir el
 * registro completo (y sin las respuestas infinitas entre entidades que se
 * referencian entre sí).</p>
 *
 * @param id       identificador del registro relacionado
 * @param etiqueta texto corto que lo identifica ante el usuario
 *
 * @author Matías López
 * @since 2026
 */
public record Ref(Long id, String etiqueta) {
}
