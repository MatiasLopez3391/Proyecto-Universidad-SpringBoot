package com.example.demo.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;

import java.util.Arrays;
import java.util.stream.Collectors;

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
        if (error instanceof InvalidFormatException formato && formato.getTargetType().isEnum()) {
            String permitidos = Arrays.stream(formato.getTargetType().getEnumConstants())
                    .map(Object::toString).collect(Collectors.joining(", "));
            return new DatosInvalidosException("El valor '" + formato.getValue() + "' no es válido para el campo '"
                    + campo(formato) + "'. Valores permitidos: " + permitidos + ".");
        }
        if (error instanceof MismatchedInputException tipo && !tipo.getPath().isEmpty()) {
            return new DatosInvalidosException("El campo '" + campo(tipo) + "' tiene un tipo de dato incorrecto.");
        }
        return new DatosInvalidosException("El cuerpo del pedido no es un JSON válido.");
    }

    /** Nombre del campo donde falló la lectura, por ejemplo {@code "viabilidad"}. */
    private static String campo(JsonMappingException error) {
        return error.getPath().stream()
                .map(JsonMappingException.Reference::getFieldName)
                .filter(nombre -> nombre != null)
                .collect(Collectors.joining("."));
    }
}
