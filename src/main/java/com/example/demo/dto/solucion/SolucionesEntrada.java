package com.example.demo.dto.solucion;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos que recibe la API para crear o modificar
 * una solución ({@code POST} y
 * {@code PATCH}). Las reglas de validación de la API están acá.
 *
 * <p>Los campos que solo existen en la respuesta se aceptan y se ignoran,
 * para que un registro se pueda reenviar tal como lo devolvió la API:
 * {@code id}, {@code etiqueta}, {@code proyectoDeGrado}. Cualquier otro campo desconocido
 * responde 400.</p>
 *
 * @param alternativas Descripción de las alternativas propuestas.
 *
 * @author Matías López
 * @since 2026
 */
@JsonIgnoreProperties({"id", "etiqueta", "proyectoDeGrado"})
public record SolucionesEntrada(
        @NotBlank(message = "es obligatorio")
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String alternativas
) {
}
