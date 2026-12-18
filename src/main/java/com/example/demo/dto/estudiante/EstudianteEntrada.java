package com.example.demo.dto.estudiante;

import com.example.demo.dto.IdRef;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Datos que recibe la API para crear o modificar
 * un estudiante ({@code POST} y
 * {@code PATCH}). Las reglas de validación de la API están acá.
 *
 * <p>Los campos que solo existen en la respuesta se aceptan y se ignoran,
 * para que un registro se pueda reenviar tal como lo devolvió la API:
 * {@code id}, {@code etiqueta}, {@code ejecucion}. Cualquier otro campo desconocido responde
 * 400.</p>
 *
 * @param nombre Nombre de pila.
 * @param apellido Apellido.
 * @param aspiranteAGrado true si aspira a graduarse.
 * @param universidad Universidad en la que estudia.
 * @param docente Docente que lo tutora.
 * @param proyectoDeGrado Proyecto de grado que realiza.
 * @param soluciones Soluciones que propone.
 *
 * @author Matías López
 * @since 2026
 */
@JsonIgnoreProperties({"id", "etiqueta", "ejecucion"})
public record EstudianteEntrada(
        @NotBlank(message = "es obligatorio")
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String nombre,
        @NotBlank(message = "es obligatorio")
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String apellido,
        boolean aspiranteAGrado,
        IdRef universidad,
        IdRef docente,
        IdRef proyectoDeGrado,
        List<IdRef> soluciones
) {
}
