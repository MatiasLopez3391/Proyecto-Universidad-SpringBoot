package com.example.demo.dto.universidad;

import com.example.demo.dto.IdRef;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Datos que recibe la API para crear o modificar
 * una universidad ({@code POST} y
 * {@code PATCH}). Las reglas de validación de la API están acá.
 *
 * <p>Los campos que solo existen en la respuesta se aceptan y se ignoran,
 * para que un registro se pueda reenviar tal como lo devolvió la API:
 * {@code id}, {@code etiqueta}. Cualquier otro campo desconocido responde 400.</p>
 *
 * @param cunaDelConocimiento Nombre histórico o fundacional de la institución.
 * @param esPublica true si es de gestión pública; false si es privada.
 * @param carreras Carreras que ofrece, elegidas del catálogo.
 * @param regiones Regiones con las que interactúa.
 *
 * @author Matías López
 * @since 2026
 */
@JsonIgnoreProperties({"id", "etiqueta"})
public record UniversidadEntrada(
        @NotBlank(message = "es obligatorio")
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String cunaDelConocimiento,
        boolean esPublica,
        List<IdRef> carreras,
        List<IdRef> regiones
) {
}
