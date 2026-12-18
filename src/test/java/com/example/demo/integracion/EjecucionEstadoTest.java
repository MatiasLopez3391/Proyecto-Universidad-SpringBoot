package com.example.demo.integracion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * El estado de una ejecución cambia solo con las acciones: comenzar, pausar,
 * reanudar, finalizar y cancelar. En los datos de ejemplo, la ejecución 1
 * está en curso y la 3, finalizada.
 */
class EjecucionEstadoTest extends PruebaDeIntegracion {

    @Test
    @DisplayName("Una ejecución nueva empieza pendiente y no acepta un estado inicial")
    void ejecucionNueva() throws Exception {
        long proyecto = json.readTree(crear("/proyectos-de-grado",
                        "{\"titulo\":\"Nuevo\",\"costo\":1,\"tiempoDeRealizacion\":1,\"viabilidad\":1}")
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asLong();

        crear("/ejecuciones", "{\"proyectoDeGrado\":{\"id\":" + proyecto + "},\"estado\":\"FINALIZADO\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El estado no se edita directamente: usa las acciones comenzar, pausar, reanudar, finalizar o cancelar."));

        crear("/ejecuciones", "{\"proyectoDeGrado\":{\"id\":" + proyecto + "},\"recursosDisponibles\":5}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.accionesDisponibles").value(contains("COMENZAR", "CANCELAR")));
    }

    @Test
    @DisplayName("Recorrido completo: pausar, reanudar y finalizar una ejecución en curso")
    void recorridoCompleto() throws Exception {
        obtener("/ejecuciones/1")
                .andExpect(jsonPath("$.accionesDisponibles").value(contains("PAUSAR", "FINALIZAR", "CANCELAR")));

        accion("/ejecuciones/1/pausar").andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PAUSADO"))
                .andExpect(jsonPath("$.accionesDisponibles").value(contains("REANUDAR", "CANCELAR")));
        accion("/ejecuciones/1/reanudar").andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_CURSO"));
        accion("/ejecuciones/1/finalizar").andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("FINALIZADO"))
                .andExpect(jsonPath("$.accionesDisponibles").isEmpty());

        // El cambio quedó guardado.
        obtener("/ejecuciones/1").andExpect(jsonPath("$.estado").value("FINALIZADO"));
    }

    @Test
    @DisplayName("Una acción que el estado actual no permite responde 409 y no cambia nada")
    void accionNoPermitida() throws Exception {
        accion("/ejecuciones/1/comenzar")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "No se puede comenzar la ejecución porque su estado es «En curso»."));

        accion("/ejecuciones/3/cancelar")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(
                        "No se puede cancelar la ejecución porque su estado es «Finalizado»."));

        obtener("/ejecuciones/1").andExpect(jsonPath("$.estado").value("EN_CURSO"));
    }

    @Test
    @DisplayName("Cancelar es posible desde un estado no final, y Cancelado es final")
    void cancelar() throws Exception {
        accion("/ejecuciones/1/cancelar").andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADO"))
                .andExpect(jsonPath("$.accionesDisponibles").isEmpty());
        accion("/ejecuciones/1/reanudar").andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Una acción sobre una ejecución inexistente responde 404")
    void ejecucionInexistente() throws Exception {
        accion("/ejecuciones/999/comenzar").andExpect(status().isNotFound());
    }
}
