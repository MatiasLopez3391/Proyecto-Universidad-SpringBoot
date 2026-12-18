package com.example.demo.integracion;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Formato de las respuestas: listas completas y relaciones como referencias. */
class SerializacionTest extends PruebaDeIntegracion {

    @ParameterizedTest(name = "GET {0} responde un JSON válido")
    @ValueSource(strings = {"/universidades", "/estudiantes", "/personal-docente", "/proyectos-de-grado",
            "/ejecuciones", "/soluciones", "/resultados", "/regiones", "/problemas", "/necesidades",
            "/recolecciones", "/recopilaciones", "/interfaces-ingreso", "/carreras", "/conocimientos"})
    @DisplayName("Todas las listas responden un JSON válido, sin referencias circulares")
    void listasValidas(String ruta) throws Exception {
        var lista = leer(ruta);
        assertThat(lista.isArray()).isTrue();
        assertThat(lista.size()).isPositive();
    }

    @Test
    @DisplayName("Las relaciones se devuelven como {id, etiqueta}")
    void relacionesComoReferencias() throws Exception {
        obtener("/estudiantes/1")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etiqueta").value("Matias Lopez"))
                .andExpect(jsonPath("$.universidad.id").value(1))
                .andExpect(jsonPath("$.universidad.etiqueta").value("ITU Mendoza"))
                .andExpect(jsonPath("$.universidad.cunaDelConocimiento").doesNotExist());
    }
}
