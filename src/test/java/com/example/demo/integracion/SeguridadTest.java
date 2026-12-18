package com.example.demo.integracion;

import com.example.demo.config.UsuariosDePrueba;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;

import static com.example.demo.config.UsuariosDePrueba.lector;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Quién puede hacer qué: sin sesión no se ve nada, un usuario con sesión puede
 * leer y solo un administrador puede crear, editar y borrar. Los errores
 * responden con Problem Details (RFC 9457), como el resto de la API.
 */
class SeguridadTest extends PruebaDeIntegracion {

    @Test
    @DisplayName("Sin sesión, la API responde 401 con Problem Details y WWW-Authenticate")
    void sinSesion() throws Exception {
        mvc.perform(get(API + "/estudiantes").with(anonymous()))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, startsWith("Bearer")))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.detail").value("Inicia sesión para usar la API."))
                .andExpect(jsonPath("$.instance").value(API + "/estudiantes"));
    }

    @Test
    @DisplayName("Un token que no es válido responde 401 sin dar detalles técnicos")
    void tokenInvalido() throws Exception {
        mvc.perform(get(API + "/estudiantes").header(HttpHeaders.AUTHORIZATION, "Bearer no-es-un-jwt"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("La sesión venció o no es válida: inicia sesión de nuevo."));
    }

    @Test
    @DisplayName("Un usuario con sesión puede leer")
    void lectorPuedeLeer() throws Exception {
        mvc.perform(get(API + "/estudiantes").with(lector())).andExpect(status().isOk());
        mvc.perform(get(API + "/estudiantes/page").with(lector())).andExpect(status().isOk());
        mvc.perform(get(API + "/universidades/1").with(lector())).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Un usuario que no es administrador no puede crear, editar, borrar ni cambiar estados")
    void lectorNoPuedeEscribir() throws Exception {
        JsonNode antes = leer("/regiones/1");
        int regiones = leer("/regiones").size();

        prohibido(post(API + "/regiones").contentType(MediaType.APPLICATION_JSON).content("{\"parteEspecificaDelPais\":\"Sur\"}"));
        prohibido(patch(API + "/regiones/1").contentType(MERGE_PATCH).content("{\"nivelGrupal\":\"Alto\"}"));
        prohibido(delete(API + "/regiones/1"));
        prohibido(post(API + "/ejecuciones/1/comenzar"));

        assertThat(leer("/regiones/1")).isEqualTo(antes);
        assertThat(leer("/regiones").size()).isEqualTo(regiones);
    }

    private void prohibido(MockHttpServletRequestBuilder pedido) throws Exception {
        mvc.perform(pedido.with(lector()))
                .andExpect(status().isForbidden())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.detail").value("Solo un administrador puede crear, editar o borrar datos."));
    }

    @Test
    @DisplayName("Un administrador puede crear")
    void administradorPuedeCrear() throws Exception {
        crear("/regiones", "{\"parteEspecificaDelPais\":\"Sur\"}").andExpect(status().isCreated());
    }

    @Test
    @DisplayName("GET /sesion dice quién inició sesión y si es administrador")
    void sesion() throws Exception {
        obtener("/sesion")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value(UsuariosDePrueba.ADMINISTRADOR))
                .andExpect(jsonPath("$.nombre").value("Ada Administradora"))
                .andExpect(jsonPath("$.administrador").value(true));

        mvc.perform(get(API + "/sesion").with(lector()))
                .andExpect(jsonPath("$.correo").value(UsuariosDePrueba.LECTOR))
                .andExpect(jsonPath("$.administrador").value(false));
    }

    @Test
    @DisplayName("Una ruta fuera de la API no está disponible, ni siquiera para un administrador")
    void fueraDeLaApi() throws Exception {
        mvc.perform(get("/actuator")).andExpect(status().isForbidden());
    }
}
