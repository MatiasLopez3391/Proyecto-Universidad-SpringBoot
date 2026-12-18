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
    @DisplayName("Un número vacío se rechaza en lugar de guardarse como 0")
    void numeroVacio() throws Exception {
        // Así llega desde el formulario un campo numérico que el usuario dejó en blanco.
        crear("/proyectos-de-grado", "{\"titulo\":\"X\",\"costo\":\"\",\"tiempoDeRealizacion\":6,\"viabilidad\":5}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El campo 'costo' debe ser un número."));

        editar("/proyectos-de-grado/1", "{\"viabilidad\":null}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El campo 'viabilidad' debe ser un número."));
    }

    @Test
    @DisplayName("Una relación uno a uno no puede apuntar a un registro que ya pertenece a otro")
    void unoAUnoOcupado() throws Exception {
        // La solución 1 pertenece al proyecto 1.
        crear("/proyectos-de-grado", "{\"titulo\":\"X\",\"costo\":1,\"tiempoDeRealizacion\":1,\"viabilidad\":1,\"soluciones\":{\"id\":1}}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.soluciones").value("ya pertenece a 'Sistema de Gestion Academica ITU'"));

        // La ejecución 1 tiene el resultado 1: el resultado 2 no puede tomarla.
        editar("/resultados/2", "{\"ejecucion\":{\"id\":1}}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.ejecucion").value(
                        "ya pertenece a 'Parcial - modulos de inscripcion y notas completados'"));
        assertThat(leer("/resultados/2").get("ejecucion").get("id").asLong()).isEqualTo(2);
    }

    @Test
    @DisplayName("Conservar la propia relación uno a uno, o elegir una libre, no es conflicto")
    void unoAUnoPropioOLibre() throws Exception {
        editar("/proyectos-de-grado/1", "{\"viabilidad\":9,\"soluciones\":{\"id\":1}}")
                .andExpect(status().isOk());

        // Al quitarle la solución al proyecto 3, otro proyecto puede usarla.
        editar("/proyectos-de-grado/3", "{\"soluciones\":null}").andExpect(status().isOk());
        crear("/proyectos-de-grado", "{\"titulo\":\"X\",\"costo\":1,\"tiempoDeRealizacion\":1,\"viabilidad\":1,\"soluciones\":{\"id\":3}}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.soluciones.id").value(3));
    }

    @Test
    @DisplayName("Una edición inválida no modifica el registro")
    void edicionInvalidaNoGuarda() throws Exception {
        editar("/estudiantes/1", "{\"nombre\":\"   \"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").value("es obligatorio"));

        assertThat(leer("/estudiantes/1").get("nombre").asString()).isEqualTo("Matias");
    }

    @Test
    @DisplayName("Un texto de más de 255 caracteres se rechaza")
    void largoMaximo() throws Exception {
        editar("/regiones/1", "{\"nivelGrupal\":\"" + "a".repeat(256) + "\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nivelGrupal").value("admite como máximo 255 caracteres"));
    }

    @Test
    @DisplayName("Un campo desconocido responde 400 y nombra el campo, también dentro de una referencia")
    void campoDesconocido() throws Exception {
        // Lo detecta la lectura del DTO de entrada: en un alta y en una edición.
        crear("/estudiantes", "{\"nombre\":\"A\",\"apellido\":\"B\",\"foo\":1}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El campo 'foo' no existe."));
        editar("/estudiantes/1", "{\"foo\":1}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El campo 'foo' no existe."));
        // En una referencia solo se aceptan id y etiqueta.
        editar("/estudiantes/1", "{\"universidad\":{\"id\":2,\"cunaDelConocimiento\":\"X\"}}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El campo 'cunaDelConocimiento' no existe."));
    }

    @Test
    @DisplayName("El estado de la ejecución no se edita directamente")
    void estadoDeLaEjecucion() throws Exception {
        // El estado solo cambia con las acciones (ver EjecucionEstadoTest).
        editar("/ejecuciones/1", "{\"estado\":\"PAUSADO\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El estado no se edita directamente: usa las acciones comenzar, pausar, reanudar, finalizar o cancelar."));
        obtener("/ejecuciones/1").andExpect(jsonPath("$.estado").value("EN_CURSO"));

        // El mismo estado que ya tiene se acepta: es lo que pasa al reenviar el registro.
        editar("/ejecuciones/1", "{\"estado\":\"EN_CURSO\",\"recursosDisponibles\":4}")
                .andExpect(status().isOk());

        // Un valor que no existe lista los valores permitidos.
        editar("/ejecuciones/1", "{\"estado\":\"Terminado\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString(
                        "Valores permitidos: PENDIENTE, EN_CURSO, PAUSADO, FINALIZADO, CANCELADO")));
    }

    @Test
    @DisplayName("La migración V3 convierte los estados de texto de los datos de ejemplo")
    void migracionDeEstados() throws Exception {
        obtener("/ejecuciones/1").andExpect(jsonPath("$.estado").value("EN_CURSO"));
        obtener("/ejecuciones/3").andExpect(jsonPath("$.estado").value("FINALIZADO"));
    }
}
