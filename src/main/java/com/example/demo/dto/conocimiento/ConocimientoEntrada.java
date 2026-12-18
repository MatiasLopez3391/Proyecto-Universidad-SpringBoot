package com.example.demo.dto.conocimiento;

import com.example.demo.dto.EntradaDeCatalogo;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos que recibe la API para crear o modificar
 * un conocimiento del catálogo ({@code POST} y
 * {@code PATCH}). Las reglas de validación de la API están acá.
 *
 * <p>Los campos que solo existen en la respuesta se aceptan y se ignoran,
 * para que un registro se pueda reenviar tal como lo devolvió la API:
 * {@code id}, {@code etiqueta}. Cualquier otro campo desconocido responde 400.</p>
 *
 * @param nombre Nombre, único sin distinguir mayúsculas.
 *
 * @author Matías López
 * @since 2026
 */
@JsonIgnoreProperties({"id", "etiqueta"})
public record ConocimientoEntrada(
        @NotBlank(message = "es obligatorio")
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String nombre
) implements EntradaDeCatalogo {
}
