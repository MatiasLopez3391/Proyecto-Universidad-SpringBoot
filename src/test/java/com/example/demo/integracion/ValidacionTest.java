package com.example.demo.integracion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Reglas de validación de los datos. */
class ValidacionTest extends PruebaDeIntegracion {

    @Test
    @DisplayName("Un estudiante sin nombre ni apellido no se crea")
    void obligatorios() throws Exception {
        crear("/estudiantes", "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").value("es obligatorio"))
                .andExpect(jsonPath("$.errores.apellido").value("es obligatorio"));
    }

    @Test
    @DisplayName("Los números fuera de rango se informan por campo")
    void rangos() throws Exception {
        crear("/proyectos-de-grado", "{\"titulo\":\"X\",\"costo\":-1,\"tiempoDeRealizacion\":0,\"viabilidad\":11}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.costo").value("no puede ser negativo"))
                .andExpect(jsonPath("$.errores.tiempoDeRealizacion").value("debe ser de al menos 1 mes"))
                .andExpect(jsonPath("$.errores.viabilidad").value("debe estar entre 1 y 10"));
    }

    @Test
    @DisplayName("Una edición inválida no modifica el registro")
    void edicionInvalidaNoGuarda() throws Exception {
        editar("/estudiantes/1", "{\"nombre\":\"   \"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").value("es obligatorio"));

        assertThat(leer("/estudiantes/1").get("nombre").asText()).isEqualTo("Matias");
    }

    @Test
    @DisplayName("Un texto de más de 255 caracteres se rechaza")
    void largoMaximo() throws Exception {
        editar("/regiones/1", "{\"nivelGrupal\":\"" + "a".repeat(256) + "\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nivelGrupal").value("admite como máximo 255 caracteres"));
    }

    @Test
    @DisplayName("El estado de la ejecución solo acepta los valores del enum")
    void estadoDeLaEjecucion() throws Exception {
        editar("/ejecuciones/1", "{\"proyectoDeGradoTerminado\":\"Terminado\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString(
                        "Valores permitidos: PENDIENTE, EN_CURSO, PAUSADO, FINALIZADO, CANCELADO")));

        editar("/ejecuciones/1", "{\"proyectoDeGradoTerminado\":\"PAUSADO\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.proyectoDeGradoTerminado").value("PAUSADO"));
    }

    @Test
    @DisplayName("La migración V3 convierte los estados de texto de los datos de ejemplo")
    void migracionDeEstados() throws Exception {
        obtener("/ejecuciones/1").andExpect(jsonPath("$.proyectoDeGradoTerminado").value("EN_CURSO"));
        obtener("/ejecuciones/3").andExpect(jsonPath("$.proyectoDeGradoTerminado").value("FINALIZADO"));
    }
}
