package com.example.demo.integracion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import tools.jackson.databind.node.ObjectNode;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Crear y editar registros, con sus relaciones. */
class EdicionTest extends PruebaDeIntegracion {

    @Test
    @DisplayName("Editar solo el nombre conserva las relaciones del estudiante")
    void editarConservaRelaciones() throws Exception {
        editar("/estudiantes/1", "{\"nombre\":\"Matías\",\"apellido\":\"López\",\"aspiranteAGrado\":true}")
                .andExpect(status().isOk());

        var estudiante = leer("/estudiantes/1");
        assertThat(estudiante.get("nombre").asString()).isEqualTo("Matías");
        assertThat(estudiante.at("/universidad/id").asLong()).isEqualTo(1);
        assertThat(estudiante.at("/docente/id").asLong()).isEqualTo(1);
        assertThat(estudiante.at("/proyectoDeGrado/id").asLong()).isEqualTo(1);
        assertThat(estudiante.at("/ejecucion/id").asLong()).isEqualTo(1);
    }

    @Test
    @DisplayName("Un registro se puede reenviar tal como lo devolvió la API")
    void reenviarLoQueDevolvioLaApi() throws Exception {
        // La respuesta trae campos calculados (etiqueta, accionesDisponibles) y las
        // relaciones como {id, etiqueta}: reenviarla no debe fallar ni cambiar nada.
        for (String ruta : new String[]{"/estudiantes/1", "/personal-docente/1", "/ejecuciones/1"}) {
            String original = json.writeValueAsString(leer(ruta));
            editar(ruta, original).andExpect(status().isOk());
            assertThat(json.writeValueAsString(leer(ruta))).isEqualTo(original);
        }
    }

    @Test
    @DisplayName("Un alta responde 201 con la URL del registro nuevo en Location")
    void altaConLocation() throws Exception {
        crear("/regiones", "{\"parteEspecificaDelPais\":\"Neuquén\"}")
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.matchesPattern(".*/api/v1/regiones/\\d+")));
    }

    @Test
    @DisplayName("Los listados siguen ordenados por id después de editar un registro")
    void listadosOrdenadosPorId() throws Exception {
        // Sin un orden explícito, PostgreSQL devolvía el registro editado al final.
        editar("/universidades/1", "{\"cunaDelConocimiento\":\"ITU\"}").andExpect(status().isOk());

        obtener("/universidades").andExpect(jsonPath("$[*].id").value(org.hamcrest.Matchers.contains(1, 2, 3)));
        obtener("/universidades/page?size=2")
                .andExpect(jsonPath("$.content[*].id").value(org.hamcrest.Matchers.contains(1, 2)))
                .andExpect(jsonPath("$.page.totalElements").value(3))
                .andExpect(jsonPath("$.page.totalPages").value(2));
        // Un orden pedido explícitamente se respeta.
        obtener("/universidades/page?sort=id,desc")
                .andExpect(jsonPath("$.content[*].id").value(org.hamcrest.Matchers.contains(3, 2, 1)));
    }

    @Test
    @DisplayName("La migración V4 convierte los atributos a booleanos y renombra el estado")
    void atributosMigrados() throws Exception {
        // Los datos de ejemplo tenían privada/publica como "Sí"/"No" y aspiranteAGrado como 0/1.
        obtener("/universidades/1").andExpect(jsonPath("$.esPublica").value(true));
        obtener("/universidades/3").andExpect(jsonPath("$.esPublica").value(false))
                .andExpect(jsonPath("$.privada").doesNotExist());
        obtener("/estudiantes/1").andExpect(jsonPath("$.aspiranteAGrado").value(true));
        obtener("/estudiantes/4").andExpect(jsonPath("$.aspiranteAGrado").value(false));
        obtener("/ejecuciones/1").andExpect(jsonPath("$.estado").value("EN_CURSO"));

        editar("/universidades/3", "{\"esPublica\":true}").andExpect(status().isOk())
                .andExpect(jsonPath("$.esPublica").value(true));
    }

    @Test
    @DisplayName("Una relación se reasigna enviando solo su id y vuelve con su etiqueta")
    void reasignarRelacion() throws Exception {
        editar("/estudiantes/1", "{\"universidad\":{\"id\":2}}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.universidad.id").value(2))
                .andExpect(jsonPath("$.universidad.etiqueta").value("UNCuyo"));

        assertThat(leer("/universidades/2").get("cunaDelConocimiento").asString())
                .as("la universidad referenciada no se modifica").isEqualTo("UNCuyo");
    }

    @Test
    @DisplayName("Una relación con id inexistente responde 400 y no guarda ningún cambio")
    void relacionInexistenteNoGuardaNada() throws Exception {
        editar("/estudiantes/1", "{\"nombre\":\"Cambiado\",\"universidad\":{\"id\":99}}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("No existe el registro con id 99 indicado en el campo universidad."));

        var estudiante = leer("/estudiantes/1");
        assertThat(estudiante.get("nombre").asString()).isEqualTo("Matias");
        assertThat(estudiante.at("/universidad/id").asLong()).isEqualTo(1);
    }

    @Test
    @DisplayName("Una relación de muchos a muchos se reemplaza con una lista de ids")
    void reemplazarDocentesDeEjecucion() throws Exception {
        editar("/ejecuciones/1", "{\"docentes\":[{\"id\":3},{\"id\":4}]}")
                .andExpect(status().isOk());

        var docentes = leer("/ejecuciones/1").get("docentes");
        assertThat(docentes).extracting(d -> d.get("id").asLong()).containsExactlyInAnyOrder(3L, 4L);
    }

    @Test
    @DisplayName("POST con un id existente crea un registro nuevo y no sobrescribe el original")
    void postIgnoraElId() throws Exception {
        crear("/universidades", "{\"id\":1,\"cunaDelConocimiento\":\"UTN Mendoza\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));

        assertThat(leer("/universidades/1").get("cunaDelConocimiento").asString()).isEqualTo("ITU Mendoza");
    }

    @Test
    @DisplayName("PATCH con un solo campo deja los demás como estaban")
    void patchDeUnCampo() throws Exception {
        var antes = leer("/proyectos-de-grado/1");
        editar("/proyectos-de-grado/1", "{\"viabilidad\":3}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.viabilidad").value(3));

        var despues = (ObjectNode) leer("/proyectos-de-grado/1");
        despues.put("viabilidad", antes.get("viabilidad").asInt());
        assertThat(despues).isEqualTo(antes);
    }

    @Test
    @DisplayName("PATCH con null en un campo obligatorio responde 400 y nombra el campo")
    void patchNullEnObligatorio() throws Exception {
        editar("/estudiantes/1", "{\"nombre\":null}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").value("es obligatorio"));
    }

    @Test
    @DisplayName("PATCH con null en una relación opcional la desvincula")
    void patchNullDesvincula() throws Exception {
        editar("/estudiantes/1", "{\"docente\":null}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.docente").value(org.hamcrest.Matchers.nullValue()));
        assertThat(leer("/estudiantes/1").at("/universidad/id").asLong())
                .as("las demás relaciones no cambian").isEqualTo(1);
    }

    @Test
    @DisplayName("PATCH también acepta application/json")
    void patchConApplicationJson() throws Exception {
        mvc.perform(patch(API + "/regiones/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nivelGrupal\":\"Alto\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nivelGrupal").value("Alto"));
    }

    @Test
    @DisplayName("PUT ya no existe: responde 405 e indica los métodos permitidos")
    void putNoPermitido() throws Exception {
        mvc.perform(put(API + "/regiones/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nivelGrupal\":\"Alto\"}"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", org.hamcrest.Matchers.containsString("PATCH")))
                .andExpect(content().contentType("application/problem+json"));
        assertThat(leer("/regiones/1").get("nivelGrupal").asString()).isNotEqualTo("Alto");
    }

    @Test
    @DisplayName("PATCH con otro tipo de contenido responde 415")
    void patchTextoPlano() throws Exception {
        mvc.perform(patch(API + "/regiones/1")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("nivelGrupal=Alto"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    @DisplayName("Editar un registro inexistente responde 404")
    void editarInexistente() throws Exception {
        editar("/estudiantes/999", "{\"nombre\":\"x\"}").andExpect(status().isNotFound());
    }
}
