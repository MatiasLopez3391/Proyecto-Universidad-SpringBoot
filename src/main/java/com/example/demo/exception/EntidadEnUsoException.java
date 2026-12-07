package com.example.demo.exception;

/**
 * Se lanza al intentar eliminar un registro que otros registros todavía usan.
 *
 * @author Matías López
 * @since 2026
 */
public class EntidadEnUsoException extends Exception {

    public EntidadEnUsoException(String mensaje) {
        super(mensaje);
    }
}
