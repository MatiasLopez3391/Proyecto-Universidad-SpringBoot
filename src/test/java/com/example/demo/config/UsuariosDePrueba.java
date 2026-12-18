package com.example.demo.config;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.List;
import java.util.Map;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

/**
 * Usuarios simulados para las pruebas: cada pedido lleva un token como el de
 * Firebase, sin llamar a Google. Los permisos salen de {@link RolesDesdeToken},
 * la misma regla que usa la aplicación.
 *
 * @author Matías López
 * @since 2026
 */
public final class UsuariosDePrueba {

    public static final String PROYECTO = "proyecto-de-prueba";
    public static final String ADMINISTRADOR = "admin@ejemplo.com";
    public static final String LECTOR = "lector@ejemplo.com";

    private static final RolesDesdeToken ROLES = new RolesDesdeToken(List.of(ADMINISTRADOR));

    private UsuariosDePrueba() {
    }

    /** Pedido de un administrador: puede leer, crear, editar y borrar. */
    public static RequestPostProcessor administrador() {
        return usuario(ADMINISTRADOR, "Ada Administradora");
    }

    /** Pedido de un usuario con sesión que no es administrador: solo puede leer. */
    public static RequestPostProcessor lector() {
        return usuario(LECTOR, "Luis Lector");
    }

    private static RequestPostProcessor usuario(String correo, String nombre) {
        return jwt().jwt(token -> token.claims(claims -> claims.putAll(claimsDeFirebase(correo, nombre))))
                .authorities(ROLES);
    }

    /** Claims de un token de Firebase de una cuenta de Google verificada. */
    public static Map<String, Object> claimsDeFirebase(String correo, String nombre) {
        return Map.of(
                "iss", "https://securetoken.google.com/" + PROYECTO,
                "aud", List.of(PROYECTO),
                "sub", "uid-" + correo,
                "email", correo,
                "email_verified", true,
                "name", nombre,
                "firebase", Map.of("sign_in_provider", "google.com"));
    }

    /** Un token construido a mano, para probar las validaciones sin red. */
    public static Jwt.Builder token() {
        return Jwt.withTokenValue("token").header("alg", "RS256");
    }
}
