package com.example.demo.integracion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Modelo normalizado (migración V6): catálogos de carreras y conocimientos,
 * ejecución del estudiante derivada de su proyecto, participación total y
 * reglas de la aplicación también en la base.
 */
class NormalizacionTest extends PruebaDeIntegracion {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    @DisplayName("La migración convierte las listas separadas por comas en catálogos")
    void listasConvertidasEnCatalogos() throws Exception {
        obtener("/universidades/2")
                .andExpect(jsonPath("$.carreras[*].etiqueta")
                        .value(containsInAnyOrder("Medicina", "Derecho", "Ingeniería", "Ciencias Exactas")))
                .andExpect(jsonPath("$.diferentesCarreras").doesNotExist());
        obtener("/personal-docente/2")
                .andExpect(jsonPath("$.conocimientos[*].etiqueta")
                        .value(containsInAnyOrder("Base de datos", "SQL", "Data Mining")))
                .andExpect(jsonPath("$.conocimiento").doesNotExist());
    }

    @Test
    @DisplayName("Una universidad elige sus carreras del catálogo con una lista de ids")
    void asignarCarreras() throws Exception {
        long id = json.readTree(crear("/carreras", "{\"nombre\":\"Arquitectura\"}")
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString()).get("id").asLong();

        editar("/universidades/3", "{\"carreras\":[{\"id\":" + id + "}]}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.carreras[*].etiqueta").value(containsInAnyOrder("Arquitectura")));
    }

    @Test
    @DisplayName("Un nombre de catálogo no se repite, sin distinguir mayúsculas ni espacios")
    void nombreUnico() throws Exception {
        crear("/carreras", "{\"nombre\":\"  medicina \"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").value("ya existe"));
        crear("/conocimientos", "{\"nombre\":\"  Kotlin \"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Kotlin"));
        // Editar un elemento sin cambiarle el nombre no choca consigo mismo.
        editar("/carreras/1", "{\"nombre\":\"Administración\"}").andExpect(status().isOk());
    }

    @Test
    @DisplayName("Una carrera que ofrece alguna universidad no se puede borrar")
    void carreraEnUsoNoSeBorra() throws Exception {
        borrar("/carreras/1")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("1 universidad")));
    }

    @Test
    @DisplayName("La ejecución del estudiante es la de su proyecto y no se edita directamente")
    void ejecucionDerivadaDelProyecto() throws Exception {
        obtener("/estudiantes/1").andExpect(jsonPath("$.ejecucion.id").value(1));

        // Si llega la ejecución en un pedido, se ignora: manda el proyecto.
        editar("/estudiantes/1", "{\"ejecucion\":{\"id\":3}}").andExpect(status().isOk())
                .andExpect(jsonPath("$.ejecucion.id").value(1));

        editar("/estudiantes/1", "{\"proyectoDeGrado\":{\"id\":2}}").andExpect(status().isOk())
                .andExpect(jsonPath("$.ejecucion.id").value(2));

        editar("/estudiantes/1", "{\"proyectoDeGrado\":null}").andExpect(status().isOk())
                .andExpect(jsonPath("$.ejecucion").value(nullValue()));
    }

    @Test
    @DisplayName("Una ejecución necesita un proyecto y un resultado necesita una ejecución (D9)")
    void participacionTotal() throws Exception {
        crear("/ejecuciones", "{\"recursosDisponibles\":3}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.proyectoDeGrado").value("es obligatorio"));
        editar("/resultados/1", "{\"ejecucion\":null}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.ejecucion").value("es obligatorio"));
    }

    @Test
    @DisplayName("La base también rechaza datos que la API no aceptaría")
    void reglasEnLaBase() {
        assertThatThrownBy(() -> jdbc.update("INSERT INTO proyecto_de_grado (titulo, costo, tiempo_de_realizacion, viabilidad) "
                + "VALUES (NULL, 1, 1, 5)"))
                .as("título obligatorio").isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO proyecto_de_grado (titulo, costo, tiempo_de_realizacion, viabilidad) "
                + "VALUES ('X', 1, 1, 11)"))
                .as("viabilidad entre 1 y 10").isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO resultados (implementacion_finalizada, "
                + "efectos_positivosynegativos, medidas_de_satisfaccion_de_diferentes_aspectos) VALUES ('X', 5, 5)"))
                .as("resultado sin ejecución").isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO carrera (nombre) VALUES ('MEDICINA')"))
                .as("nombre repetido con otras mayúsculas").isInstanceOf(DataIntegrityViolationException.class);

        assertThat(jdbc.queryForObject("SELECT count(*) FROM information_schema.columns "
                + "WHERE table_name = 'estudiante' AND column_name = 'ejecucion_id'", Integer.class))
                .as("la columna redundante ya no existe").isZero();
    }
}
