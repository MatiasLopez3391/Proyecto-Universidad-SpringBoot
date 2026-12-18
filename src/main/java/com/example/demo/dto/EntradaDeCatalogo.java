package com.example.demo.dto;

/**
 * Lo que tienen en común las entradas de los catálogos (carreras,
 * conocimientos): un nombre.
 *
 * @author Matías López
 * @since 2026
 */
public interface EntradaDeCatalogo {

    /** @return nombre del elemento del catálogo */
    String nombre();
}
