package com.example.demo.integracion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Relaciones alineadas con el diagrama de clases (migraciones V5 y V5.1). */
class RelacionesTest extends PruebaDeIntegracion {

    @Test
    @DisplayName("La migración pasa necesidades y problemas a la interfaz de su recolección")
    void necesidadesYProblemasEnLaInterfaz() throws Exception {
        // Antes: la necesidad 1 pertenecía a la recolección 1 y al problema 1.
        obtener("/necesidades/1")
                .andExpect(jsonPath("$.interfaces[*].id").value(org.hamcrest.Matchers.contains(1)))
                .andExpect(jsonPath("$.problema").doesNotExist())
                .andExpect(jsonPath("$.recoleccion").doesNotExist());
        obtener("/problemas/1").andExpect(jsonPath("$.interfaces[*].id").value(org.hamcrest.Matchers.contains(1)));
        obtener("/problemas/2").andExpect(jsonPath("$.interfaces[*].id").value(org.hamcrest.Matchers.contains(2)));
    }

    @Test
    @DisplayName("Cada docente conserva su universidad, ahora en una lista")
    void docenteConVariasUniversidades() throws Exception {
        obtener("/personal-docente/3")
                .andExpect(jsonPath("$.universidades[*].id").value(org.hamcrest.Matchers.contains(2)))
                .andExpect(jsonPath("$.universidad").doesNotExist());

        editar("/personal-docente/3", "{\"universidades\":[{\"id\":1},{\"id\":2}]}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.universidades[*].etiqueta")
                        .value(org.hamcrest.Matchers.containsInAnyOrder("ITU Mendoza", "UNCuyo")));
    }

    @Test
    @DisplayName("Las relaciones nuevas del diagrama vienen con datos de ejemplo")
    void relacionesNuevas() throws Exception {
        obtener("/universidades/2").andExpect(jsonPath("$.regiones[*].id")
                .value(org.hamcrest.Matchers.containsInAnyOrder(1, 2)));
        obtener("/recolecciones/1").andExpect(jsonPath("$.universidad.etiqueta").value("ITU Mendoza"));
        obtener("/personal-docente/1").andExpect(jsonPath("$.recopilacion.id").value(1));
        // El estudiante 1 piensa la solución de su proyecto (la 1).
        obtener("/estudiantes/1").andExpect(jsonPath("$.soluciones[*].id").value(org.hamcrest.Matchers.contains(1)));
        obtener("/resultados/1").andExpect(jsonPath("$.soluciones").doesNotExist());
    }

    @Test
    @DisplayName("Una relación muchos a muchos se reemplaza enviando la lista de ids")
    void editarMuchosAMuchos() throws Exception {
        editar("/universidades/1", "{\"regiones\":[{\"id\":2},{\"id\":3}]}").andExpect(status().isOk());
        var regiones = leer("/universidades/1").get("regiones");
        assertThat(regiones).hasSize(2);

        // La región 3 ahora interactúa con dos universidades: no se puede borrar.
        borrar("/regiones/3")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("2 universidades")));
    }
}
