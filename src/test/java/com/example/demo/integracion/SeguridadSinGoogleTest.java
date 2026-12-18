package com.example.demo.integracion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Si el token no se puede verificar por un problema del servidor (aquí, las
 * claves de Google no se pueden descargar), la API responde 503 con Problem
 * Details en lugar de un 500 genérico.
 */
class SeguridadSinGoogleTest extends PruebaDeIntegracion {

    @MockitoBean
    private JwtDecoder decodificador;

    @Test
    @DisplayName("Si no se pueden obtener las claves de Google, responde 503 con Problem Details")
    void sinClavesDeGoogle() throws Exception {
        given(decodificador.decode(anyString())).willThrow(new JwtException("No se pudo descargar el JWK set"));

        mvc.perform(get(API + "/estudiantes").header(HttpHeaders.AUTHORIZATION, "Bearer token"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.detail")
                        .value("No se pudo verificar la sesión en este momento. Intenta de nuevo en unos minutos."));
    }
}
