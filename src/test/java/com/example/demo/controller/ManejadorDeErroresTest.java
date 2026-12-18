package com.example.demo.controller;

import com.example.demo.config.JacksonConfig;
import com.example.demo.exception.DatosInvalidosException;
import com.example.demo.exception.EntidadEnUsoException;
import com.example.demo.exception.RecursoNoEncontradoException;
import com.example.demo.exception.ValidacionException;
import com.example.demo.service.EstudianteService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Prueba la capa web de forma aislada: el servicio es un simulacro (mock) y
 * se verifica que cada error llegue al cliente con su código HTTP y en el
 * formato RFC 9457 (Problem Details).
 */
@WebMvcTest(EstudianteController.class)
@Import(JacksonConfig.class)
class ManejadorDeErroresTest {

    private static final String ESTUDIANTES = "/api/v1/estudiantes";
    private static final MediaType PROBLEM_JSON = MediaType.APPLICATION_PROBLEM_JSON;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private EstudianteService servicio;

    @Test
    @DisplayName("Un registro inexistente responde 404 con Problem Details")
    void registroInexistente() throws Exception {
        given(servicio.findById(999L)).willThrow(new RecursoNoEncontradoException("No existe ningún registro con id 999."));

        mvc.perform(get(ESTUDIANTES + "/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.detail").value("No existe ningún registro con id 999."))
                .andExpect(jsonPath("$.properties").doesNotExist());
    }

    @Test
    @DisplayName("Borrar un registro con asociados responde 409")
    void registroEnUso() throws Exception {
        willThrow(new EntidadEnUsoException("No se puede eliminar porque tiene registros asociados: 1 estudiante."))
                .given(servicio).delete(1L);

        mvc.perform(delete(ESTUDIANTES + "/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("registros asociados")));
    }

    @Test
    @DisplayName("Un borrado exitoso responde 204 sin cuerpo")
    void borradoExitoso() throws Exception {
        mvc.perform(delete(ESTUDIANTES + "/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    @DisplayName("Los errores de validación se detallan por campo en 'errores'")
    void erroresDeValidacion() throws Exception {
        given(servicio.save(org.mockito.ArgumentMatchers.any()))
                .willThrow(new ValidacionException(Map.of("nombre", "es obligatorio")));

        mvc.perform(post(ESTUDIANTES).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Hay datos inválidos."))
                .andExpect(jsonPath("$.errores.nombre").value("es obligatorio"));
    }

    @Test
    @DisplayName("Datos inválidos del servicio responden 400")
    void datosInvalidos() throws Exception {
        given(servicio.update(org.mockito.ArgumentMatchers.eq(1L), org.mockito.ArgumentMatchers.any()))
                .willThrow(new DatosInvalidosException("No existe el registro con id 99 indicado en el campo universidad."));

        mvc.perform(patch(ESTUDIANTES + "/1").contentType(MediaType.APPLICATION_JSON).content("{\"universidad\":{\"id\":99}}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("id 99")));
    }

    @Test
    @DisplayName("Un campo desconocido en un POST responde 400 y nombra el campo")
    void campoDesconocido() throws Exception {
        mvc.perform(post(ESTUDIANTES).contentType(MediaType.APPLICATION_JSON).content("{\"foo\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El campo 'foo' no existe."));
    }

    @Test
    @DisplayName("Un JSON mal formado responde 400")
    void jsonMalFormado() throws Exception {
        mvc.perform(post(ESTUDIANTES).contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El cuerpo del pedido no es un JSON válido."));
    }

    @Test
    @DisplayName("Un id que no es número responde 400")
    void idNoNumerico() throws Exception {
        mvc.perform(get(ESTUDIANTES + "/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El valor 'abc' no es válido para 'id'."));
    }

    @Test
    @DisplayName("Un método no permitido responde 405 en castellano")
    void metodoNoPermitido() throws Exception {
        // PUT se reemplazó por PATCH en las ediciones.
        mvc.perform(put(ESTUDIANTES + "/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().contentType(PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("El método PUT no está permitido en esta ruta."));
    }

    @Test
    @DisplayName("Un Content-Type no soportado responde 415")
    void tipoDeContenidoNoSoportado() throws Exception {
        mvc.perform(post(ESTUDIANTES).contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));
    }

    @Test
    @DisplayName("Un error inesperado responde 500 sin exponer el detalle interno")
    void errorInesperado() throws Exception {
        given(servicio.findAll()).willThrow(new IllegalStateException("SELECT * FROM secreto"));

        mvc.perform(get(ESTUDIANTES))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Ocurrió un error inesperado."))
                .andExpect(content().string(not(containsString("secreto"))));
    }
}
