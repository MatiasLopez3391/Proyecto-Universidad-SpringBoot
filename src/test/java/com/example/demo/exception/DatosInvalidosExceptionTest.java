package com.example.demo.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

/** Mensajes de {@link DatosInvalidosException#desdeJson} para errores de lectura de JSON. */
class DatosInvalidosExceptionTest {

    enum Color { ROJO, VERDE }

    record ConColor(Color color) { }

    private final JsonMapper json = JsonMapper.builder().build();

    @Test
    @DisplayName("Un valor que no está en el enum lista los valores permitidos")
    void valorDeEnumInvalido() {
        JacksonException error = catchThrowableOfType(JacksonException.class,
                () -> json.readValue("{\"color\":\"AZUL\"}", ConColor.class));

        assertThat(DatosInvalidosException.desdeJson(error).getMessage())
                .isEqualTo("El valor 'AZUL' no es válido para el campo 'color'. Valores permitidos: ROJO, VERDE.");
    }

    @Test
    @DisplayName("Un JSON mal formado da un mensaje general")
    void jsonMalFormado() {
        JacksonException error = catchThrowableOfType(JacksonException.class,
                () -> json.readValue("{\"color\":", ConColor.class));

        assertThat(DatosInvalidosException.desdeJson(error).getMessage())
                .isEqualTo("El cuerpo del pedido no es un JSON válido.");
    }
}
