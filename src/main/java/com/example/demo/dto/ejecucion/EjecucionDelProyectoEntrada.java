package com.example.demo.dto.ejecucion;

import com.example.demo.dto.IdRef;
import com.example.demo.model.EstadoEjecucion;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Datos que recibe la API para crear o modificar
 * una ejecución de proyecto ({@code POST} y
 * {@code PATCH}). Las reglas de validación de la API están acá.
 *
 * <p>Los campos que solo existen en la respuesta se aceptan y se ignoran,
 * para que un registro se pueda reenviar tal como lo devolvió la API:
 * {@code id}, {@code etiqueta}, {@code resultados}, {@code accionesDisponibles}. Cualquier
 * otro campo desconocido responde 400.</p>
 *
 * @param estado Estado actual. No se edita: cambia con las acciones (comenzar, pausar, reanudar,
 *        finalizar, cancelar); solo se acepta el valor que ya tiene, para poder reenviar lo que
 *        devolvió la API.
 * @param recursosDisponibles Recursos disponibles.
 * @param proyectoDeGrado Proyecto que ejecuta; obligatorio.
 * @param docentes Docentes que participan.
 *
 * @author Matías López
 * @since 2026
 */
@JsonIgnoreProperties({"id", "etiqueta", "resultados", "accionesDisponibles"})
public record EjecucionDelProyectoEntrada(
        EstadoEjecucion estado,
        @Min(value = 0, message = "no pueden ser negativos")
        int recursosDisponibles,
        @NotNull(message = "es obligatorio")
        IdRef proyectoDeGrado,
        List<IdRef> docentes
) {
}
