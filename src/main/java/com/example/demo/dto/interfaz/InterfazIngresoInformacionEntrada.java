package com.example.demo.dto.interfaz;

import com.example.demo.dto.IdRef;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos que recibe la API para crear o modificar
 * una interfaz de ingreso ({@code POST} y
 * {@code PATCH}). Las reglas de validación de la API están acá.
 *
 * <p>Los campos que solo existen en la respuesta se aceptan y se ignoran,
 * para que un registro se pueda reenviar tal como lo devolvió la API:
 * {@code id}, {@code etiqueta}. Cualquier otro campo desconocido responde 400.</p>
 *
 * @param comentariosAbiertosEnLinea Comentarios abiertos en línea.
 * @param formularioEnLinea Formulario en línea.
 * @param plataformaDeSoftware Plataforma de software.
 * @param recoleccion Recolección en la que se usa (una recolección tiene una sola interfaz).
 *
 * @author Matías López
 * @since 2026
 */
@JsonIgnoreProperties({"id", "etiqueta"})
public record InterfazIngresoInformacionEntrada(
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String comentariosAbiertosEnLinea,
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String formularioEnLinea,
        @NotBlank(message = "es obligatorio")
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String plataformaDeSoftware,
        IdRef recoleccion
) {
}
