package com.example.demo.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Responde los errores de sesión y de permisos en el mismo formato que el resto
 * de la API: <a href="https://www.rfc-editor.org/rfc/rfc9457">RFC 9457</a>
 * ({@code application/problem+json}).
 *
 * <ul>
 *   <li><b>401</b>: no hay token, o venció, o no es válido.</li>
 *   <li><b>403</b>: hay sesión, pero el usuario no es administrador.</li>
 *   <li><b>503</b>: el token no se pudo verificar por un problema del servidor,
 *       por ejemplo porque no se pudieron descargar las claves de Google. La
 *       causa queda en el log.</li>
 * </ul>
 *
 * <p>Estos errores ocurren en los filtros de Spring Security, antes de llegar a
 * los controladores, así que {@code ManejadorDeErrores} no los ve. Primero se
 * delega en los manejadores de Spring Security, que fijan el código y la
 * cabecera {@code WWW-Authenticate: Bearer} que pide el RFC 6750; después se
 * escribe el cuerpo. El detalle técnico del token rechazado no se envía.</p>
 *
 * @author Matías López
 * @since 2026
 */
public class ErroresDeSeguridad implements AuthenticationEntryPoint, AccessDeniedHandler {

    private static final Logger log = LoggerFactory.getLogger(ErroresDeSeguridad.class);

    private final AuthenticationEntryPoint sinSesion = new BearerTokenAuthenticationEntryPoint();
    private final AccessDeniedHandler sinPermiso = new BearerTokenAccessDeniedHandler();
    private final ObjectMapper json;

    public ErroresDeSeguridad(ObjectMapper json) {
        this.json = json;
    }

    @Override
    public void commence(HttpServletRequest pedido, HttpServletResponse respuesta, AuthenticationException e)
            throws IOException, ServletException {
        if (e instanceof AuthenticationServiceException) {
            log.error("No se pudo verificar un token", e);
            respuesta.setStatus(HttpStatus.SERVICE_UNAVAILABLE.value());
            escribir(pedido, respuesta, "No se pudo verificar la sesión en este momento. Intenta de nuevo en unos minutos.");
            return;
        }
        sinSesion.commence(pedido, respuesta, e);
        String detalle;
        if (e instanceof InvalidBearerTokenException) {
            detalle = "La sesión venció o no es válida: inicia sesión de nuevo.";
        } else if (respuesta.getStatus() == HttpStatus.UNAUTHORIZED.value()) {
            detalle = "Inicia sesión para usar la API.";
        } else {
            detalle = "La cabecera Authorization no es válida.";
        }
        escribir(pedido, respuesta, detalle);
    }

    @Override
    public void handle(HttpServletRequest pedido, HttpServletResponse respuesta, AccessDeniedException e)
            throws IOException, ServletException {
        sinPermiso.handle(pedido, respuesta, e);
        escribir(pedido, respuesta, "Solo un administrador puede crear, editar o borrar datos.");
    }

    private void escribir(HttpServletRequest pedido, HttpServletResponse respuesta, String detalle) throws IOException {
        HttpStatus estado = HttpStatus.valueOf(respuesta.getStatus());
        Map<String, Object> problema = new LinkedHashMap<>();
        problema.put("type", "about:blank");
        problema.put("title", estado.getReasonPhrase());
        problema.put("status", estado.value());
        problema.put("detail", detalle);
        problema.put("instance", pedido.getRequestURI());

        // Sin charset, como las demás respuestas de la API: JSON siempre va en UTF-8 (RFC 8259),
        // y Jackson escribe los bytes en UTF-8.
        respuesta.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        respuesta.getOutputStream().write(json.writeValueAsBytes(problema));
    }
}
