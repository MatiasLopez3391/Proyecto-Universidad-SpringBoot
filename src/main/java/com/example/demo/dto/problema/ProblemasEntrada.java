package com.example.demo.dto.problema;

import com.example.demo.dto.IdRef;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Datos que recibe la API para crear o modificar
 * un problema ({@code POST} y
 * {@code PATCH}). Las reglas de validación de la API están acá.
 *
 * <p>Los campos que solo existen en la respuesta se aceptan y se ignoran,
 * para que un registro se pueda reenviar tal como lo devolvió la API:
 * {@code id}, {@code etiqueta}. Cualquier otro campo desconocido responde 400.</p>
 *
 * @param definir Definición del problema.
 * @param region Región que lo presenta.
 * @param interfaces Interfaces de ingreso que lo relevan.
 *
 * @author Matías López
 * @since 2026
 */
@JsonIgnoreProperties({"id", "etiqueta"})
public record ProblemasEntrada(
        @NotBlank(message = "es obligatorio")
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String definir,
        IdRef region,
        List<IdRef> interfaces
) {
}
