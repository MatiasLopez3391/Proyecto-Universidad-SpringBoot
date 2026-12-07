package com.example.demo.controller;

import com.example.demo.exception.DatosInvalidosException;
import com.example.demo.exception.EntidadEnUsoException;
import com.example.demo.exception.RecursoNoEncontradoException;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;

/**
 * Traduce las excepciones de la aplicación a respuestas HTTP.
 *
 * <p>Los controladores no capturan errores: cada excepción llega acá y se
 * responde con el código que corresponde.</p>
 *
 * <table>
 *   <caption>Códigos de respuesta</caption>
 *   <tr><td>400</td><td>Datos inválidos: JSON mal formado, campo inexistente, relación con id inexistente.</td></tr>
 *   <tr><td>404</td><td>El registro pedido no existe.</td></tr>
 *   <tr><td>409</td><td>No se puede eliminar porque otros registros lo usan.</td></tr>
 *   <tr><td>500</td><td>Error inesperado. El detalle queda en el log, no en la respuesta.</td></tr>
 * </table>
 *
 * @author Matías López
 * @since 2026
 */
@RestControllerAdvice
public class ManejadorDeErrores {

    private static final Logger log = LoggerFactory.getLogger(ManejadorDeErrores.class);

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, String>> noEncontrado(RecursoNoEncontradoException e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(EntidadEnUsoException.class)
    public ResponseEntity<Map<String, String>> enUso(EntidadEnUsoException e) {
        return responder(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(DatosInvalidosException.class)
    public ResponseEntity<Map<String, String>> datosInvalidos(DatosInvalidosException e) {
        return responder(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /** JSON mal formado o con un campo desconocido en un POST. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> jsonIlegible(HttpMessageNotReadableException e) {
        String mensaje = e.getCause() instanceof JsonProcessingException jackson
                ? DatosInvalidosException.desdeJson(jackson).getMessage()
                : "El cuerpo del pedido no es un JSON válido.";
        return responder(HttpStatus.BAD_REQUEST, mensaje);
    }

    /** Un id que no es un número, por ejemplo {@code /estudiantes/abc}. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> parametroInvalido(MethodArgumentTypeMismatchException e) {
        return responder(HttpStatus.BAD_REQUEST, "El valor '" + e.getValue() + "' no es válido para '" + e.getName() + "'.");
    }

    /** Una restricción de la base que el código no anticipó. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> restriccion(DataIntegrityViolationException e) {
        log.warn("Restricción de la base violada", e);
        return responder(HttpStatus.CONFLICT, "La operación no respeta las reglas de la base de datos.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> inesperado(Exception e) {
        log.error("Error inesperado", e);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado.");
    }

    private ResponseEntity<Map<String, String>> responder(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(Map.of("error", mensaje));
    }
}
