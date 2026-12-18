package com.example.demo.config;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Map;

/**
 * Reglas propias de esta aplicación para un token de Firebase, además de las
 * estándar (firma, emisor, audiencia y vencimiento):
 * <ul>
 *   <li>el token tiene un correo y está verificado ({@code email_verified});</li>
 *   <li>la sesión se inició con Google ({@code firebase.sign_in_provider}).</li>
 * </ul>
 *
 * <p>El correo decide quién es administrador, así que no se acepta uno que
 * nadie verificó. Y aunque el proyecto de Firebase active otro método de
 * acceso, esta API solo acepta el de Google.</p>
 *
 * @author Matías López
 * @since 2026
 */
public class ValidadorDeFirebase implements OAuth2TokenValidator<Jwt> {

    static final String PROVEEDOR_GOOGLE = "google.com";

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        String correo = token.getClaimAsString("email");
        if (correo == null || correo.isBlank()) {
            return error("El token no tiene un correo.");
        }
        if (!Boolean.TRUE.equals(token.getClaimAsBoolean("email_verified"))) {
            return error("El correo de la cuenta no está verificado.");
        }
        Map<String, Object> firebase = token.getClaimAsMap("firebase");
        if (firebase == null || !PROVEEDOR_GOOGLE.equals(firebase.get("sign_in_provider"))) {
            return error("La sesión tiene que iniciarse con Google.");
        }
        return OAuth2TokenValidatorResult.success();
    }

    private static OAuth2TokenValidatorResult error(String descripcion) {
        return OAuth2TokenValidatorResult.failure(new OAuth2Error(OAuth2ErrorCodes.INVALID_TOKEN, descripcion, null));
    }
}
