package com.example.demo.dto;

/**
 * Lo que tienen en común las respuestas de la API: un {@code id} y una
 * {@code etiqueta} que identifica al registro ante el usuario.
 *
 * @author Matías López
 * @since 2026
 */
public interface Recurso {

    /** @return identificador del registro */
    Long id();

    /** @return texto corto que identifica al registro, por ejemplo el nombre de una universidad */
    String etiqueta();
}
