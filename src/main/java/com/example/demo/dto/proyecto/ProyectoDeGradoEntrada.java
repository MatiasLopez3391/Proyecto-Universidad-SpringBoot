package com.example.demo.dto.proyecto;

import com.example.demo.dto.IdRef;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos que recibe la API para crear o modificar
 * un proyecto de grado ({@code POST} y
 * {@code PATCH}). Las reglas de validación de la API están acá.
 *
 * <p>Los campos que solo existen en la respuesta se aceptan y se ignoran,
 * para que un registro se pueda reenviar tal como lo devolvió la API:
 * {@code id}, {@code etiqueta}. Cualquier otro campo desconocido responde 400.</p>
 *
 * @param titulo Título del proyecto.
 * @param alcance Alcance.
 * @param objetivo Objetivo.
 * @param costo Costo estimado.
 * @param planDeProyecto Plan de trabajo.
 * @param tiempoDeRealizacion Duración en meses.
 * @param viabilidad Viabilidad, de 1 a 10.
 * @param soluciones Solución que implementa (una solución pertenece a un solo proyecto).
 *
 * @author Matías López
 * @since 2026
 */
@JsonIgnoreProperties({"id", "etiqueta"})
public record ProyectoDeGradoEntrada(
        @NotBlank(message = "es obligatorio")
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String titulo,
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String alcance,
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String objetivo,
        @Min(value = 0, message = "no puede ser negativo")
        int costo,
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String planDeProyecto,
        @Min(value = 1, message = "debe ser de al menos 1 mes")
        int tiempoDeRealizacion,
        @Min(value = 1, message = "debe estar entre 1 y 10")
        @Max(value = 10, message = "debe estar entre 1 y 10")
        int viabilidad,
        IdRef soluciones
) {
}
