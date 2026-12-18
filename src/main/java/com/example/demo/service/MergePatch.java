package com.example.demo.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

import java.util.Map;

/**
 * Aplica un parche JSON Merge Patch (RFC 7396) sobre un documento JSON.
 *
 * <p>Cada campo del parche reemplaza al del documento; si los dos son
 * objetos, se combinan campo por campo. Las listas se reemplazan completas.
 * Los campos que el parche no trae quedan como estaban.</p>
 *
 * <p><b>Una diferencia deliberada con el RFC:</b> un campo en {@code null}
 * queda en {@code null} en lugar de desaparecer del documento. Para un DTO es
 * lo mismo (un campo ausente o nulo no tiene valor), salvo en los campos
 * numéricos: ausente se leería como {@code 0} y el dato se perdería en
 * silencio; en {@code null}, la lectura falla y la API responde
 * "debe ser un número".</p>
 *
 * @author Matías López
 * @since 2026
 * @see <a href="https://www.rfc-editor.org/rfc/rfc7396">RFC 7396</a>
 */
public final class MergePatch {

    private MergePatch() {
    }

    /**
     * Aplica el parche sobre el documento, modificándolo.
     *
     * @param documento objeto JSON con el estado actual
     * @param parche    objeto JSON con los cambios
     * @return el mismo {@code documento}, ya modificado
     */
    public static ObjectNode aplicar(ObjectNode documento, ObjectNode parche) {
        for (Map.Entry<String, JsonNode> cambio : parche.properties()) {
            String campo = cambio.getKey();
            JsonNode valor = cambio.getValue();
            if (valor.isObject() && documento.get(campo) instanceof ObjectNode actual) {
                aplicar(actual, (ObjectNode) valor);
            } else {
                documento.set(campo, valor.deepCopy());
            }
        }
        return documento;
    }
}
