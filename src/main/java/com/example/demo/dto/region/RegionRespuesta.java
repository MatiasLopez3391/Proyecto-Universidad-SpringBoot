package com.example.demo.dto.region;

import com.example.demo.dto.Recurso;

/**
 * Lo que devuelve la API para una región. Las relaciones salen como
 * {@code {id, etiqueta}}.
 *
 * @param id Identificador del registro.
 * @param etiqueta Texto corto que identifica al registro.
 * @param aspectosSocioCulturales Aspectos socioculturales.
 * @param nivelGrupal Nivel grupal.
 * @param nivelPersonal Nivel personal.
 * @param parteEspecificaDelPais Parte del país.
 *
 * @author Matías López
 * @since 2026
 */
public record RegionRespuesta(
        Long id,
        String etiqueta,
        String aspectosSocioCulturales,
        String nivelGrupal,
        String nivelPersonal,
        String parteEspecificaDelPais
) implements Recurso {
}
