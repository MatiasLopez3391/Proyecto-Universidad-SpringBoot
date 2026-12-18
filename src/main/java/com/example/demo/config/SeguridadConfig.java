package com.example.demo.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.ObjectPostProcessor;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationEntryPointFailureHandler;
import tools.jackson.databind.ObjectMapper;

import java.util.Collection;

/**
 * Seguridad de la API: cada pedido trae el ID token de Firebase en
 * {@code Authorization: Bearer <token>}, y el backend lo valida por su cuenta.
 *
 * <p><b>Cómo se valida un token.</b> Sin llamar a Firebase en cada pedido: la
 * firma se comprueba con las claves públicas de Google, que se descargan una
 * vez y se guardan en memoria. Además, el emisor tiene que ser
 * {@code https://securetoken.google.com/<proyecto>}, la audiencia el id del
 * proyecto, el token no puede estar vencido y se aplican las reglas de
 * {@link ValidadorDeFirebase}. No hace falta el SDK de administración de
 * Firebase ni guardar credenciales de Google en el servidor.</p>
 *
 * <p><b>Quién puede hacer qué.</b></p>
 * <ul>
 *   <li>{@code GET} en {@code /api/**}: cualquier usuario con sesión.</li>
 *   <li>{@code POST}, {@code PATCH} y {@code DELETE}: solo los administradores
 *       ({@link RolesDesdeToken}).</li>
 *   <li>Cualquier otra ruta: nadie.</li>
 * </ul>
 *
 * <p>No hay sesión de servidor ni cookies: cada pedido se autentica con su
 * token. Por eso no aplica la protección CSRF, que existe para las cookies que
 * el navegador envía solo.</p>
 *
 * @author Matías López
 * @since 2026
 */
@Configuration
@EnableConfigurationProperties(PropiedadesDeSeguridad.class)
public class SeguridadConfig {

    private static final Logger log = LoggerFactory.getLogger(SeguridadConfig.class);

    @Bean
    SecurityFilterChain seguridad(HttpSecurity http, RolesDesdeToken roles, ErroresDeSeguridad errores) {
        JwtAuthenticationConverter permisos = new JwtAuthenticationConverter();
        permisos.setJwtGrantedAuthoritiesConverter(roles);

        http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(acceso -> acceso
                        // Spring Boot reenvía a /error los errores que no maneja la aplicación.
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/**").authenticated()
                        .requestMatchers(HttpMethod.HEAD, "/api/**").authenticated()
                        .requestMatchers("/api/**").hasRole(RolesDesdeToken.ROL_ADMINISTRADOR)
                        .anyRequest().denyAll())
                .oauth2ResourceServer(servidor -> servidor
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(permisos))
                        .authenticationEntryPoint(errores)
                        .accessDeniedHandler(errores)
                        .withObjectPostProcessor(respuestaSiNoSePuedeVerificar(errores)))
                .exceptionHandling(excepciones -> excepciones
                        .authenticationEntryPoint(errores)
                        .accessDeniedHandler(errores));
        return http.build();
    }

    /**
     * Si el token no se puede verificar por un problema del servidor (por
     * ejemplo, no se pudieron descargar las claves de Google), Spring Security
     * deja pasar la excepción y la respuesta sería un 500 genérico. Así llega a
     * {@link ErroresDeSeguridad}, que responde 503 con Problem Details.
     */
    private static ObjectPostProcessor<BearerTokenAuthenticationFilter> respuestaSiNoSePuedeVerificar(
            ErroresDeSeguridad errores) {
        return new ObjectPostProcessor<>() {
            @Override
            public <F extends BearerTokenAuthenticationFilter> F postProcess(F filtro) {
                AuthenticationEntryPointFailureHandler fallo = new AuthenticationEntryPointFailureHandler(errores);
                fallo.setRethrowAuthenticationServiceException(false);
                filtro.setAuthenticationFailureHandler(fallo);
                return filtro;
            }
        };
    }

    @Bean
    JwtDecoder decodificadorDeTokens(PropiedadesDeSeguridad propiedades) {
        NimbusJwtDecoder decodificador = NimbusJwtDecoder.withJwkSetUri(propiedades.jwkSetUri()).build();
        decodificador.setJwtValidator(validaciones(propiedades));
        return decodificador;
    }

    @Bean
    RolesDesdeToken roles(PropiedadesDeSeguridad propiedades) {
        RolesDesdeToken roles = new RolesDesdeToken(propiedades.administradores());
        if (roles.sinAdministradores()) {
            log.warn("No hay administradores configurados (APP_ADMINS): nadie va a poder crear, editar ni borrar.");
        }
        return roles;
    }

    @Bean
    ErroresDeSeguridad erroresDeSeguridad(ObjectMapper json) {
        return new ErroresDeSeguridad(json);
    }

    /**
     * Todas las comprobaciones que tiene que pasar un token, salvo la firma,
     * que la hace el decodificador. Es estático para probarlo sin red.
     */
    static OAuth2TokenValidator<Jwt> validaciones(PropiedadesDeSeguridad propiedades) {
        String proyecto = propiedades.firebaseProjectId();
        OAuth2TokenValidator<Jwt> audiencia = new JwtClaimValidator<Collection<String>>(
                JwtClaimNames.AUD, destinatarios -> destinatarios != null && destinatarios.contains(proyecto));
        return new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(propiedades.emisor()),
                audiencia,
                new ValidadorDeFirebase());
    }
}
