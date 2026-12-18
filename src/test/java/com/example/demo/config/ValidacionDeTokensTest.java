package com.example.demo.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static com.example.demo.config.UsuariosDePrueba.ADMINISTRADOR;
import static com.example.demo.config.UsuariosDePrueba.PROYECTO;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Prueba, sin red, las comprobaciones que tiene que pasar un token de Firebase
 * (salvo la firma) y cómo se deciden los permisos a partir del correo.
 */
class ValidacionDeTokensTest {

    private final OAuth2TokenValidator<Jwt> validaciones = SeguridadConfig.validaciones(
            new PropiedadesDeSeguridad(PROYECTO, List.of(ADMINISTRADOR), "https://claves.invalid"));

    /** Un token válido de una hora, con los cambios que pida cada prueba. */
    private Jwt token(Consumer<Map<String, Object>> cambios) {
        Instant ahora = Instant.now();
        return UsuariosDePrueba.token()
                .claims(claims -> {
                    claims.putAll(UsuariosDePrueba.claimsDeFirebase(ADMINISTRADOR, "Ada"));
                    cambios.accept(claims);
                })
                .issuedAt(ahora.minusSeconds(60))
                .expiresAt(ahora.plusSeconds(3600))
                .build();
    }

    private OAuth2TokenValidatorResult validar(Consumer<Map<String, Object>> cambios) {
        return validaciones.validate(token(cambios));
    }

    @Test
    @DisplayName("Acepta un token de Firebase de una cuenta de Google verificada")
    void tokenValido() {
        assertThat(validar(claims -> { }).hasErrors()).isFalse();
    }

    @Test
    @DisplayName("Rechaza un token de otro proyecto: otro emisor u otra audiencia")
    void otroProyecto() {
        assertThat(validar(claims -> claims.put("iss", "https://securetoken.google.com/otro")).hasErrors()).isTrue();
        assertThat(validar(claims -> claims.put("aud", List.of("otro"))).hasErrors()).isTrue();
    }

    @Test
    @DisplayName("Rechaza un token vencido")
    void tokenVencido() {
        Instant hace2Horas = Instant.now().minusSeconds(7200);
        Jwt vencido = UsuariosDePrueba.token()
                .claims(claims -> claims.putAll(UsuariosDePrueba.claimsDeFirebase(ADMINISTRADOR, "Ada")))
                .issuedAt(hace2Horas)
                .expiresAt(hace2Horas.plusSeconds(3600))
                .build();

        assertThat(validaciones.validate(vencido).hasErrors()).isTrue();
    }

    @Test
    @DisplayName("Rechaza un correo sin verificar o un token sin correo")
    void correoNoVerificado() {
        assertThat(validar(claims -> claims.put("email_verified", false)).getErrors())
                .anySatisfy(error -> assertThat(error.getDescription()).isEqualTo("El correo de la cuenta no está verificado."));
        assertThat(validar(claims -> claims.remove("email")).getErrors())
                .anySatisfy(error -> assertThat(error.getDescription()).isEqualTo("El token no tiene un correo."));
    }

    @Test
    @DisplayName("Rechaza una sesión iniciada con otro método que no sea Google")
    void otroProveedor() {
        assertThat(validar(claims -> claims.put("firebase", Map.of("sign_in_provider", "password"))).getErrors())
                .anySatisfy(error -> assertThat(error.getDescription()).isEqualTo("La sesión tiene que iniciarse con Google."));
    }

    @Test
    @DisplayName("Es administrador quien está en la lista, sin distinguir mayúsculas ni espacios")
    void administradores() {
        RolesDesdeToken roles = new RolesDesdeToken(List.of(" Ana@Ejemplo.com ", ""));

        Collection<GrantedAuthority> ana = roles.convert(token(claims -> claims.put("email", "ana@ejemplo.COM")));
        Collection<GrantedAuthority> otro = roles.convert(token(claims -> claims.put("email", "otro@ejemplo.com")));

        assertThat(ana).containsExactly(RolesDesdeToken.ADMINISTRADOR);
        assertThat(otro).isEmpty();
        assertThat(roles.sinAdministradores()).isFalse();
        assertThat(new RolesDesdeToken(List.of("", " ")).sinAdministradores()).isTrue();
    }
}
