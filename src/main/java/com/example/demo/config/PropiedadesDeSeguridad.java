package com.example.demo.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * Configuración del login con Google mediante Firebase Authentication
 * (prefijo {@code app.seguridad} en {@code application.properties}).
 *
 * <p>Se valida al arrancar: sin el id del proyecto la aplicación no inicia,
 * porque ningún token podría validarse y toda la API respondería 401.</p>
 *
 * @param firebaseProjectId id del proyecto de Firebase; es la audiencia de los
 *                          tokens y forma parte de su emisor
 * @param administradores   correos que pueden crear, editar y borrar
 * @param jwkSetUri         claves públicas con las que Google firma los tokens,
 *                          en formato JWK
 * @author Matías López
 * @since 2026
 */
@Validated
@ConfigurationProperties("app.seguridad")
public record PropiedadesDeSeguridad(
        @NotBlank(message = "falta el id del proyecto de Firebase: define la variable de entorno FIREBASE_PROJECT_ID")
        String firebaseProjectId,
        @DefaultValue List<String> administradores,
        @DefaultValue("https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com")
        String jwkSetUri
) {

    /** Emisor que Firebase pone en los tokens de este proyecto. */
    public String emisor() {
        return "https://securetoken.google.com/" + firebaseProjectId;
    }
}
