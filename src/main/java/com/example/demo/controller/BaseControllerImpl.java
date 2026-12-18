package com.example.demo.controller;

import com.example.demo.dto.Recurso;
import com.example.demo.service.BaseService;
import tools.jackson.databind.JsonNode;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.Serializable;
import java.net.URI;

/**
 * Implementación abstracta y genérica de los controladores REST del sistema.
 *
 * <p>Provee los seis endpoints CRUD estándar para cualquier entidad.
 * Todos los controladores concretos (ej. {@code EstudianteController})
 * extienden esta clase sin necesidad de reimplementar ningún método.</p>
 *
 * <p>Los endpoints no capturan excepciones: los errores del servicio
 * los traduce {@link ManejadorDeErrores} al código HTTP que corresponde.</p>
 *
 * <p>No hace falta habilitar CORS: el frontend llama a {@code /api} en su
 * propio origen y Vite reenvía esas llamadas al backend (ver
 * {@code frontend/vite.config.js}).</p>
 *
 * @param <I>  DTO de entrada del recurso
 * @param <O>  DTO de respuesta del recurso
 * @param <ID> tipo del identificador
 * @param <S>  tipo del servicio asociado
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseController
 * @see BaseService
 */
public abstract class BaseControllerImpl<I extends Record, O extends Recurso, ID extends Serializable,
        S extends BaseService<I, O, ID>> implements BaseController<ID> {

    /** Tipo de contenido de JSON Merge Patch (RFC 7396). */
    public static final String MERGE_PATCH_JSON = "application/merge-patch+json";

    /**
     * Servicio de negocio inyectado por el constructor de cada subclase.
     */
    protected final S servicio;

    /**
     * Constructor que recibe el servicio específico de la entidad.
     *
     * @param servicio servicio de negocio para la entidad concreta
     */
    protected BaseControllerImpl(S servicio) {
        this.servicio = servicio;
    }

    /** Lista todos los registros. Responde 200. */
    @GetMapping("")
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(servicio.findAll());
    }

    /** Lista los registros paginados. Responde 200. */
    @GetMapping("/page")
    public ResponseEntity<?> getAll(Pageable pageable) {
        return ResponseEntity.ok(servicio.findAll(pageable));
    }

    /** Devuelve un registro. Responde 200, o 404 si no existe. */
    @GetMapping("/{id}")
    public ResponseEntity<?> getOne(@PathVariable ID id) {
        return ResponseEntity.ok(servicio.findById(id));
    }

    /**
     * Crea un registro. Responde 201 con la cabecera {@code Location} (la URL
     * del registro nuevo), o 400 si los datos no son válidos.
     */
    @PostMapping("")
    public ResponseEntity<?> save(@RequestBody JsonNode cuerpo) {
        O creado = servicio.save(cuerpo);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    /**
     * Modifica solo los campos recibidos, con la semántica de JSON Merge Patch
     * (RFC 7396): un campo ausente no cambia y uno en {@code null} se borra.
     * Acepta {@code application/merge-patch+json} y {@code application/json}.
     * Responde 200, 400 si los datos no son válidos, 404 si no existe o 415 con
     * otro tipo de contenido.
     */
    @PatchMapping(value = "/{id}", consumes = {MERGE_PATCH_JSON, MediaType.APPLICATION_JSON_VALUE})
    public ResponseEntity<?> update(@PathVariable ID id, @RequestBody JsonNode cambios) {
        return ResponseEntity.ok(servicio.update(id, cambios));
    }

    /** Elimina un registro. Responde 204, 404 si no existe o 409 si tiene registros asociados. */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable ID id) {
        servicio.delete(id);
        return ResponseEntity.noContent().build();
    }
}
