package com.example.demo.dto.resultado;

import com.example.demo.dto.IdRef;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Datos que recibe la API para crear o modificar
 * los resultados de una ejecución ({@code POST} y
 * {@code PATCH}). Las reglas de validación de la API están acá.
 *
 * <p>Los campos que solo existen en la respuesta se aceptan y se ignoran,
 * para que un registro se pueda reenviar tal como lo devolvió la API:
 * {@code id}, {@code etiqueta}. Cualquier otro campo desconocido responde 400.</p>
 *
 * @param implementacionFinalizada Descripción de la implementación terminada.
 * @param efectosPositivosYNegativos Efectos observados, de 1 a 10.
 * @param medidasDeSatisfaccionDeDiferentesAspectos Satisfacción medida, de 1 a 10.
 * @param ejecucion Ejecución que los produjo; obligatoria.
 *
 * @author Matías López
 * @since 2026
 */
@JsonIgnoreProperties({"id", "etiqueta"})
public record ResultadosEntrada(
        @NotBlank(message = "es obligatorio")
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String implementacionFinalizada,
        @Min(value = 1, message = "debe estar entre 1 y 10")
        @Max(value = 10, message = "debe estar entre 1 y 10")
        int efectosPositivosYNegativos,
        @Min(value = 1, message = "debe estar entre 1 y 10")
        @Max(value = 10, message = "debe estar entre 1 y 10")
        int medidasDeSatisfaccionDeDiferentesAspectos,
        @NotNull(message = "es obligatorio")
        IdRef ejecucion
) {
}
