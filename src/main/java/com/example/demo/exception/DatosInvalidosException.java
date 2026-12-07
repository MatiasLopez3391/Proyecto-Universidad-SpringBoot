package com.example.demo.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;

/**
 * Se lanza cuando los datos recibidos no son válidos: un JSON mal formado,
 * un campo que no existe o una relación con un id inexistente.
 * El manejador de errores la responde con 400 Bad Request.
 *
 * @author Matías López
 * @since 2026
 */
public class DatosInvalidosException extends RuntimeException {

    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }

    /**
     * Traduce un error de lectura de JSON a un mensaje para el usuario.
     *
     * @param error excepción lanzada por Jackson
     * @return la excepción con un mensaje legible
     */
    public static DatosInvalidosException desdeJson(JsonProcessingException error) {
        if (error instanceof UnrecognizedPropertyException campo) {
            return new DatosInvalidosException("El campo '" + campo.getPropertyName() + "' no existe.");
        }
        return new DatosInvalidosException("El cuerpo del pedido no es un JSON válido.");
    }
}
