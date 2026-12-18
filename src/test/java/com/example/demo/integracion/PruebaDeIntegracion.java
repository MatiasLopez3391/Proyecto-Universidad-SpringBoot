package com.example.demo.integracion;

import com.example.demo.config.ComoAdministrador;
import io.zonky.test.db.AutoConfigureEmbeddedDatabase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;

import static io.zonky.test.db.AutoConfigureEmbeddedDatabase.DatabaseProvider.EMBEDDED;
import static io.zonky.test.db.AutoConfigureEmbeddedDatabase.RefreshMode.AFTER_EACH_TEST_METHOD;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

/**
 * Base de las pruebas de integración: levanta la aplicación completa contra
 * un PostgreSQL 16 embebido (no requiere Docker), con las mismas migraciones
 * de Flyway y los datos de ejemplo.
 *
 * <p>Después de cada prueba la base vuelve al estado inicial, así que cada
 * prueba puede modificar datos sin afectar a las demás.</p>
 *
 * <p>Cada pedido llega con el token de un administrador ({@link ComoAdministrador}).</p>
 */
@SpringBootTest
@ComoAdministrador
@AutoConfigureMockMvc
@AutoConfigureEmbeddedDatabase(provider = EMBEDDED, refresh = AFTER_EACH_TEST_METHOD)
abstract class PruebaDeIntegracion {

    protected static final String API = "/api/v1";

    protected static final MediaType MERGE_PATCH = MediaType.parseMediaType("application/merge-patch+json");

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected ObjectMapper json;

    protected ResultActions obtener(String ruta) throws Exception {
        return mvc.perform(get(API + ruta));
    }

    protected ResultActions crear(String ruta, String cuerpo) throws Exception {
        return mvc.perform(post(API + ruta).contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    /** PATCH con JSON Merge Patch (RFC 7396), como lo envía el frontend. */
    protected ResultActions editar(String ruta, String cuerpo) throws Exception {
        return mvc.perform(patch(API + ruta).contentType(MERGE_PATCH).content(cuerpo));
    }

    /** POST sin cuerpo, para acciones como {@code /ejecuciones/1/comenzar}. */
    protected ResultActions accion(String ruta) throws Exception {
        return mvc.perform(post(API + ruta));
    }

    protected ResultActions borrar(String ruta) throws Exception {
        return mvc.perform(delete(API + ruta));
    }

    /** Lee la respuesta de un GET como JSON (en UTF-8: MockMvc usa ISO-8859-1 si no se indica). */
    protected JsonNode leer(String ruta) throws Exception {
        return json.readTree(obtener(ruta).andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8));
    }
}
