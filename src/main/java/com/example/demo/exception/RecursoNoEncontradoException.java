package com.example.demo.exception;

/**
 * Se lanza cuando se pide un registro que no existe.
 * El manejador de errores la responde con 404 Not Found.
 *
 * @author Matías López
 * @since 2026
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
