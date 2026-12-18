package com.example.demo.dto.recopilacion;

import com.example.demo.dto.IdRef;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos que recibe la API para crear o modificar
 * una recopilación ({@code POST} y
 * {@code PATCH}). Las reglas de validación de la API están acá.
 *
 * <p>Los campos que solo existen en la respuesta se aceptan y se ignoran,
 * para que un registro se pueda reenviar tal como lo devolvió la API:
 * {@code id}, {@code etiqueta}. Cualquier otro campo desconocido responde 400.</p>
 *
 * @param datosMayorFavorabilidad Datos de mayor favorabilidad.
 * @param datosMayorUrgencia Datos de mayor urgencia.
 * @param recoleccion Recolección que resume (una recolección tiene una sola recopilación).
 *
 * @author Matías López
 * @since 2026
 */
@JsonIgnoreProperties({"id", "etiqueta"})
public record RecopilacionEntrada(
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String datosMayorFavorabilidad,
        @NotBlank(message = "es obligatorio")
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String datosMayorUrgencia,
        IdRef recoleccion
) {
}
