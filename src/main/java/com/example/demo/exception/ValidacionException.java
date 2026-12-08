package com.example.demo.exception;

import java.util.Map;

/**
 * Se lanza cuando un registro no cumple las reglas de validación.
 * El manejador de errores la responde con 400 Bad Request e incluye
 * el detalle de cada campo en la propiedad {@code errores}.
 *
 * @author Matías López
 * @since 2026
 */
public class ValidacionException extends RuntimeException {

    private final Map<String, String> errores;

    /**
     * @param errores mensaje de error por campo, por ejemplo
     *                {@code {"nombre": "es obligatorio"}}
     */
    public ValidacionException(Map<String, String> errores) {
        super("Hay datos inválidos.");
        this.errores = errores;
    }

    public Map<String, String> getErrores() {
        return errores;
    }
}
