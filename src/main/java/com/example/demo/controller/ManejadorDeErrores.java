package com.example.demo.controller;

import com.example.demo.exception.DatosInvalidosException;
import com.example.demo.exception.EntidadEnUsoException;
import com.example.demo.exception.RecursoNoEncontradoException;
import com.example.demo.exception.TransicionDeEstadoException;
import com.example.demo.exception.ValidacionException;
import tools.jackson.core.JacksonException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Traduce las excepciones a respuestas HTTP con el formato estándar
 * <a href="https://www.rfc-editor.org/rfc/rfc9457">RFC 9457 (Problem Details)</a>.
 *
 * <p>Toda respuesta de error tiene el tipo {@code application/problem+json}
 * y esta forma:</p>
 * <pre>
 * {
 *   "title": "Not Found",
 *   "status": 404,
 *   "detail": "No existe ningún registro con id 999."
 * }
 * </pre>
 *
 * <p>Extiende {@link ResponseEntityExceptionHandler}, que ya responde con
 * este formato y el código correcto a los errores propios de Spring MVC
 * (URL inexistente 404, método no permitido 405, tipo de contenido no
 * soportado 415, etc.). Esta clase agrega los errores de la aplicación.</p>
 *
 * <table>
 *   <caption>Errores de la aplicación</caption>
 *   <tr><td>400</td><td>Datos inválidos: JSON mal formado, campo inexistente, relación con id inexistente
 *   o un campo que no cumple las validaciones (en ese caso, la propiedad {@code errores} detalla cada campo).</td></tr>
 *   <tr><td>404</td><td>El registro pedido no existe.</td></tr>
 *   <tr><td>409</td><td>No se puede eliminar porque otros registros lo usan.</td></tr>
 *   <tr><td>500</td><td>Error inesperado. El detalle queda en el log, no en la respuesta.</td></tr>
 * </table>
 *
 * @author Matías López
 * @since 2026
 */
@RestControllerAdvice
public class ManejadorDeErrores extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ManejadorDeErrores.class);

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail noEncontrado(RecursoNoEncontradoException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(EntidadEnUsoException.class)
    public ProblemDetail enUso(EntidadEnUsoException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(TransicionDeEstadoException.class)
    public ProblemDetail transicionInvalida(TransicionDeEstadoException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(DatosInvalidosException.class)
    public ProblemDetail datosInvalidos(DatosInvalidosException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /** Campos que no cumplen las validaciones: se detalla cada uno en "errores". */
    @ExceptionHandler(ValidacionException.class)
    public ProblemDetail validacion(ValidacionException e) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
        problema.setProperty("errores", e.getErrores());
        return problema;
    }

    /** Una restricción de la base que el código no anticipó. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail restriccion(DataIntegrityViolationException e) {
        log.warn("Restricción de la base violada", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "La operación no respeta las reglas de la base de datos.");
    }

    /** Cualquier otro error: se registra en el log y no se expone su detalle. */
    @ExceptionHandler(Exception.class)
    public ProblemDetail inesperado(Exception e) {
        log.error("Error inesperado", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error inesperado.");
    }

    /** JSON mal formado o con un campo desconocido en un POST: mensaje en castellano. */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        String detalle = ex.getCause() instanceof JacksonException jackson
                ? DatosInvalidosException.desdeJson(jackson).getMessage()
                : "El cuerpo del pedido no es un JSON válido.";
        return handleExceptionInternal(ex, ProblemDetail.forStatusAndDetail(status, detalle), headers, status, request);
    }

    /** Un parámetro con un valor inválido, por ejemplo {@code /estudiantes/abc}. */
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex,
                                                        HttpHeaders headers,
                                                        HttpStatusCode status,
                                                        WebRequest request) {
        String nombre = ex instanceof MethodArgumentTypeMismatchException argumento
                ? argumento.getName() : ex.getPropertyName();
        String detalle = "El valor '" + ex.getValue() + "' no es válido para '" + nombre + "'.";
        return handleExceptionInternal(ex, ProblemDetail.forStatusAndDetail(status, detalle), headers, status, request);
    }
}
