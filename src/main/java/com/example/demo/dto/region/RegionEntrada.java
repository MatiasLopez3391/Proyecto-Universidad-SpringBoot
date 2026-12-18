package com.example.demo.dto.region;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos que recibe la API para crear o modificar
 * una región ({@code POST} y
 * {@code PATCH}). Las reglas de validación de la API están acá.
 *
 * <p>Los campos que solo existen en la respuesta se aceptan y se ignoran,
 * para que un registro se pueda reenviar tal como lo devolvió la API:
 * {@code id}, {@code etiqueta}. Cualquier otro campo desconocido responde 400.</p>
 *
 * @param aspectosSocioCulturales Aspectos socioculturales.
 * @param nivelGrupal Nivel grupal.
 * @param nivelPersonal Nivel personal.
 * @param parteEspecificaDelPais Parte del país.
 *
 * @author Matías López
 * @since 2026
 */
@JsonIgnoreProperties({"id", "etiqueta"})
public record RegionEntrada(
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String aspectosSocioCulturales,
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String nivelGrupal,
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String nivelPersonal,
        @NotBlank(message = "es obligatorio")
        @Size(max = 255, message = "admite como máximo 255 caracteres")
        String parteEspecificaDelPais
) {
}
