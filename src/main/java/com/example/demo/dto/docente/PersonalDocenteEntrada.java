package com.example.demo.dto.docente;

import com.example.demo.dto.IdRef;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Datos que recibe la API para crear o modificar
 * un docente ({@code POST} y
 * {@code PATCH}). Las reglas de validación de la API están acá.
 *
 * <p>Los campos que solo existen en la respuesta se aceptan y se ignoran,
 * para que un registro se pueda reenviar tal como lo devolvió la API:
 * {@code id}, {@code etiqueta}. Cualquier otro campo desconocido responde 400.</p>
 *
 * @param nombre Nombre de pila.
 * @param apellido Apellido.
 * @param conocimientos Áreas de conocimiento que domina, elegidas del catálogo.
 * @param experiencia Descripción de la experiencia profesional.
 * @param trayectoria Años de trayectoria docente.
 * @param universidades Universidades en las que enseña.
 * @param recopilacion Recopilación que consulta.
 *
 * @author Matías López
 * @since 2026
 */
@JsonIgnoreProperties({"id", "etiqueta"})
public record PersonalDocenteEntrada(
        @NotBlank(message = "es obligatorio")
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String nombre,
        @NotBlank(message = "es obligatorio")
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String apellido,
        List<IdRef> conocimientos,
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String experiencia,
        @Min(value = 0, message = "no puede ser negativa")
        int trayectoria,
        List<IdRef> universidades,
        IdRef recopilacion
) {
}
