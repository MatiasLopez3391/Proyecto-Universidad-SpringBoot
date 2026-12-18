package com.example.demo.exception;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.InvalidFormatException;
import tools.jackson.databind.exc.MismatchedInputException;
import tools.jackson.databind.exc.UnrecognizedPropertyException;

import java.util.Arrays;
import java.util.Objects;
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
    public static DatosInvalidosException desdeJson(JacksonException error) {
        // Una regla del modelo que se rompió mientras Jackson leía el JSON (por ejemplo,
        // cambiar el estado de una ejecución) ya trae su propio mensaje.
        if (error.getCause() instanceof DatosInvalidosException propia) {
            return propia;
        }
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
            // Un número vacío, nulo o con texto: Jackson 3 ya no lo convierte en 0.
            if (esNumero(tipo.getTargetType())) {
                return new DatosInvalidosException("El campo '" + campo(tipo) + "' debe ser un número.");
            }
            return new DatosInvalidosException("El campo '" + campo(tipo) + "' tiene un tipo de dato incorrecto.");
        }
        return new DatosInvalidosException("El cuerpo del pedido no es un JSON válido.");
    }

    /** Nombre del campo donde falló la lectura, por ejemplo {@code "viabilidad"}. */
    private static String campo(JacksonException error) {
        return error.getPath().stream()
                .map(JacksonException.Reference::getPropertyName)
                .filter(Objects::nonNull)
                .collect(Collectors.joining("."));
    }

    /** Indica si el campo destino es numérico: {@code int}, {@code Integer}, {@code double}, etc. */
    private static boolean esNumero(Class<?> tipo) {
        return tipo != null && (Number.class.isAssignableFrom(tipo)
                || (tipo.isPrimitive() && tipo != boolean.class && tipo != char.class));
    }
}
