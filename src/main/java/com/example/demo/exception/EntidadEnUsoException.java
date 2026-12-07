package com.example.demo.exception;

/**
 * Se lanza al intentar eliminar un registro que otros registros todavía usan.
 * El manejador de errores la responde con 409 Conflict.
 *
 * @author Matías López
 * @since 2026
 */
public class EntidadEnUsoException extends RuntimeException {

    public EntidadEnUsoException(String mensaje) {
        super(mensaje);
    }
}
