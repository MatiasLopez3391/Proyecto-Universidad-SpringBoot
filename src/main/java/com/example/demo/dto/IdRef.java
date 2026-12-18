package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Referencia a un registro relacionado, tal como la recibe la API:
 * {@code {"id": 1}}.
 *
 * <p>Si llega con su {@code etiqueta} (por ejemplo, al reenviar lo que
 * devolvió un GET), la etiqueta se ignora. Cualquier otro campo responde 400.</p>
 *
 * @param id identificador del registro relacionado
 *
 * @author Matías López
 * @since 2026
 */
@JsonIgnoreProperties("etiqueta")
public record IdRef(Long id) {
}
