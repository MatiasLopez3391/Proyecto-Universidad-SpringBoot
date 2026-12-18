package com.example.demo.integracion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Reglas de eliminación: asociaciones que bloquean y composiciones del diagrama UML. */
class EliminacionTest extends PruebaDeIntegracion {

    @Test
    @DisplayName("No se puede borrar una universidad con docentes y estudiantes, y no se borra nada")
    void universidadConAsociadosNoSeBorra() throws Exception {
        borrar("/universidades/1")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "No se puede eliminar porque tiene registros asociados: 3 docentes, 5 estudiantes "
                                + "y 1 recolección de información. "
                                + "Reasígnalos o elimínalos primero."));

        obtener("/universidades/1").andExpect(status().isOk());
        obtener("/estudiantes/1").andExpect(status().isOk());
    }

    @Test
    @DisplayName("No se puede borrar un proyecto con estudiantes")
    void proyectoConEstudiantes() throws Exception {
        borrar("/proyectos-de-grado/1")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("2 estudiantes")));
    }

    @Test
    @DisplayName("Borrar un proyecto sin asociados borra su ejecución y sus resultados (composición)")
    void composicionSeBorraConSuTodo() throws Exception {
        for (int estudiante : new int[]{5, 6}) {
            editar("/estudiantes/" + estudiante, "{\"proyectoDeGrado\":{\"id\":2}}")
                    .andExpect(status().isOk());
        }

        borrar("/proyectos-de-grado/3").andExpect(status().isNoContent());

        obtener("/proyectos-de-grado/3").andExpect(status().isNotFound());
        obtener("/ejecuciones/3").andExpect(status().isNotFound());
        obtener("/resultados/3").andExpect(status().isNotFound());
        obtener("/soluciones/3").andExpect(status().isOk());   // agregación: se conserva
        obtener("/estudiantes/5").andExpect(status().isOk());  // asociación: se conserva
    }

    @Test
    @DisplayName("Borrar una ejecución borra sus resultados y deja su proyecto y sus estudiantes")
    void borrarEjecucionDirectamente() throws Exception {
        // Los estudiantes 5 y 6 son del proyecto 3: no bloquean, porque la ejecución no es suya.
        borrar("/ejecuciones/3").andExpect(status().isNoContent());

        obtener("/ejecuciones/3").andExpect(status().isNotFound());
        obtener("/resultados/3").andExpect(status().isNotFound());   // composición: se borra con la ejecución
        obtener("/proyectos-de-grado/3").andExpect(status().isOk()); // el proyecto queda, ahora sin ejecución
        obtener("/estudiantes/5").andExpect(status().isOk())
                .andExpect(jsonPath("$.proyectoDeGrado.id").value(3))
                .andExpect(jsonPath("$.ejecucion").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    @DisplayName("Borrar un resultado deja su solución y su ejecución")
    void borrarResultadoDirectamente() throws Exception {
        borrar("/resultados/1").andExpect(status().isNoContent());

        obtener("/resultados/1").andExpect(status().isNotFound());
        obtener("/soluciones/1").andExpect(status().isOk());
        obtener("/ejecuciones/1").andExpect(status().isOk());
    }

    @Test
    @DisplayName("Borrar una recopilación y una interfaz deja la recolección a la que pertenecen")
    void borrarPartesDeLaRecoleccion() throws Exception {
        // En los datos de ejemplo, los docentes 1 y 2 participan en la recopilación 1,
        // y la interfaz 1 registró el problema 1 y las necesidades 1 y 4.
        borrar("/recopilaciones/1")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("2 docentes")));
        borrar("/interfaces-ingreso/1")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("1 problema y 2 necesidades")));

        editar("/personal-docente/1", "{\"recopilacion\":null}").andExpect(status().isOk());
        editar("/personal-docente/2", "{\"recopilacion\":null}").andExpect(status().isOk());
        editar("/problemas/1", "{\"interfaces\":[]}").andExpect(status().isOk());
        editar("/necesidades/1", "{\"interfaces\":[]}").andExpect(status().isOk());
        editar("/necesidades/4", "{\"interfaces\":[]}").andExpect(status().isOk());

        borrar("/recopilaciones/1").andExpect(status().isNoContent());
        borrar("/interfaces-ingreso/1").andExpect(status().isNoContent());

        obtener("/recolecciones/1").andExpect(status().isOk());
    }

    @Test
    @DisplayName("Un registro sin asociados se borra")
    void borradoSimple() throws Exception {
        borrar("/estudiantes/4").andExpect(status().isNoContent());
        obtener("/estudiantes/4").andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Borrar un registro inexistente responde 404")
    void borrarInexistente() throws Exception {
        borrar("/estudiantes/999").andExpect(status().isNotFound());
    }
}
