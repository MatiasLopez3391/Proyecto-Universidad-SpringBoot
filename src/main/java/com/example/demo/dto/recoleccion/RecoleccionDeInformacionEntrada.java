package com.example.demo.dto.recoleccion;

import com.example.demo.dto.IdRef;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos que recibe la API para crear o modificar
 * una recolección de información ({@code POST} y
 * {@code PATCH}). Las reglas de validación de la API están acá.
 *
 * <p>Los campos que solo existen en la respuesta se aceptan y se ignoran,
 * para que un registro se pueda reenviar tal como lo devolvió la API:
 * {@code id}, {@code etiqueta}. Cualquier otro campo desconocido responde 400.</p>
 *
 * @param datosDeLosAfectados Datos de los afectados.
 * @param datosDeLosDirectamenteInteresados Datos de los directamente interesados.
 * @param universidad Universidad que la realizó.
 *
 * @author Matías López
 * @since 2026
 */
@JsonIgnoreProperties({"id", "etiqueta"})
public record RecoleccionDeInformacionEntrada(
        @NotBlank(message = "es obligatorio")
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String datosDeLosAfectados,
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String datosDeLosDirectamenteInteresados,
        IdRef universidad
) {
}
