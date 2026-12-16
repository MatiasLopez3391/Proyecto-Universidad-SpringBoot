package com.example.demo.exception;

/**
 * Se lanza al aplicar una acción que el estado actual no permite, por ejemplo
 * finalizar una ejecución que todavía no comenzó.
 * El manejador de errores la responde con 409 Conflict.
 *
 * @author Matías López
 * @since 2026
 */
public class TransicionDeEstadoException extends RuntimeException {

    public TransicionDeEstadoException(String mensaje) {
        super(mensaje);
    }
}
