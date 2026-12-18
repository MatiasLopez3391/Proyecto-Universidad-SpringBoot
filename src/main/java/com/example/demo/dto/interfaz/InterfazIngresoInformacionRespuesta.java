package com.example.demo.dto.interfaz;

import com.example.demo.dto.Recurso;

/**
 * Lo que devuelve la API para una interfaz de ingreso. Las relaciones salen como
 * {@code {id, etiqueta}}.
 *
 * @param id Identificador del registro.
 * @param etiqueta Texto corto que identifica al registro.
 * @param comentariosAbiertosEnLinea Comentarios abiertos en línea.
 * @param formularioEnLinea Formulario en línea.
 * @param plataformaDeSoftware Plataforma de software.
 *
 * @author Matías López
 * @since 2026
 */
public record InterfazIngresoInformacionRespuesta(
        Long id,
        String etiqueta,
        String comentariosAbiertosEnLinea,
        String formularioEnLinea,
        String plataformaDeSoftware
) implements Recurso {
}
