package com.example.demo.dto.interfaz;

import com.example.demo.dto.Recurso;
import com.example.demo.dto.Ref;

/**
 * Lo que devuelve la API para una interfaz de ingreso. Las relaciones salen como
 * {@code {id, etiqueta}}.
 *
 * @param id Identificador del registro.
 * @param etiqueta Texto corto que identifica al registro.
 * @param comentariosAbiertosEnLinea Comentarios abiertos en línea.
 * @param formularioEnLinea Formulario en línea.
 * @param plataformaDeSoftware Plataforma de software.
 * @param recoleccion Recolección en la que se usa (una recolección tiene una sola interfaz).
 *
 * @author Matías López
 * @since 2026
 */
public record InterfazIngresoInformacionRespuesta(
        Long id,
        String etiqueta,
        String comentariosAbiertosEnLinea,
        String formularioEnLinea,
        String plataformaDeSoftware,
        Ref recoleccion
) implements Recurso {
}
