package com.example.demo.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Los ejemplos del apéndice A del RFC 7396 que parten de un objeto. Los que
 * ponen un campo en {@code null} muestran la diferencia deliberada de
 * {@link MergePatch}: el campo queda en {@code null} en lugar de desaparecer.
 */
class MergePatchTest {

    private final ObjectMapper json = JsonMapper.builder().build();

    @ParameterizedTest(name = "{0} + {1} = {2}")
    @CsvSource(delimiter = '|', value = {
            "{\"a\":\"b\"}                    | {\"a\":\"c\"}                      | {\"a\":\"c\"}",
            "{\"a\":\"b\"}                    | {\"b\":\"c\"}                      | {\"a\":\"b\",\"b\":\"c\"}",
            "{\"a\":\"b\"}                    | {\"a\":null}                       | {\"a\":null}",
            "{\"a\":\"b\",\"b\":\"c\"}        | {\"a\":null}                       | {\"a\":null,\"b\":\"c\"}",
            "{\"a\":[\"b\"]}                  | {\"a\":\"c\"}                      | {\"a\":\"c\"}",
            "{\"a\":\"c\"}                    | {\"a\":[\"b\"]}                    | {\"a\":[\"b\"]}",
            "{\"a\":{\"b\":\"c\"}}            | {\"a\":{\"b\":\"d\",\"c\":null}}   | {\"a\":{\"b\":\"d\",\"c\":null}}",
            "{\"a\":[{\"b\":\"c\"}]}          | {\"a\":[1]}                        | {\"a\":[1]}",
            "{\"e\":null}                     | {\"a\":1}                          | {\"e\":null,\"a\":1}",
            "{}                               | {\"a\":{\"bb\":{\"ccc\":null}}}    | {\"a\":{\"bb\":{\"ccc\":null}}}",
    })
    @DisplayName("Aplica los ejemplos del RFC 7396, conservando los null")
    void ejemplosDelRfc(String documento, String parche, String esperado) {
        ObjectNode original = (ObjectNode) json.readTree(documento);
        ObjectNode cambios = (ObjectNode) json.readTree(parche);
        String cambiosAntes = cambios.toString();

        ObjectNode resultado = MergePatch.aplicar(original, cambios);

        assertThat(resultado).isEqualTo(json.readTree(esperado));
        assertThat(cambios.toString()).as("el parche no se modifica").isEqualTo(cambiosAntes);
    }
}
