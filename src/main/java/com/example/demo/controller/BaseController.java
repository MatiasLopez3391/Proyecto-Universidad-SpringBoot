package com.example.demo.controller;

import com.example.demo.model.Base;
import tools.jackson.databind.JsonNode;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import java.io.Serializable;

/**
 * Contrato genérico de controlador REST para operaciones CRUD.
 *
 * <p>Define los seis endpoints estándar que cualquier controlador
 * del sistema debe exponer. {@link BaseControllerImpl} provee la
 * implementación por defecto para todos ellos.</p>
 *
 * @param <E>  tipo de la entidad, debe extender {@link Base}
 * @param <ID> tipo del identificador, generalmente {@code Long}
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseControllerImpl
 */
public interface BaseController<E extends Base, ID extends Serializable> {

    /**
     * Lista todas las entidades sin paginar.
     * Mapeado a {@code GET /api/v1/{recurso}}.
     *
     * @return 200 OK con la lista
     */
    ResponseEntity<?> getAll();

    /**
     * Lista las entidades de forma paginada.
     * Mapeado a {@code GET /api/v1/{recurso}/page}.
     *
     * @param pageable parámetros de paginación
     * @return 200 OK con la página
     */
    ResponseEntity<?> getAll(Pageable pageable);

    /**
     * Obtiene una entidad por su identificador.
     * Mapeado a {@code GET /api/v1/{recurso}/{id}}.
     *
     * @param id identificador del registro
     * @return 200 OK con la entidad, o 404 si no existe
     */
    ResponseEntity<?> getOne(@PathVariable ID id);

    /**
     * Crea una nueva entidad.
     * Mapeado a {@code POST /api/v1/{recurso}}.
     *
     * @param entity datos de la entidad a crear
     * @return 201 Created con la entidad guardada, o 400 si los datos no son válidos
     */
    ResponseEntity<?> save(@RequestBody E entity);

    /**
     * Modifica los campos enviados de una entidad existente (JSON Merge Patch, RFC 7396).
     * Mapeado a {@code PATCH /api/v1/{recurso}/{id}}.
     *
     * @param id      identificador del registro a modificar
     * @param cambios JSON con los campos a modificar; un campo en {@code null} se borra
     * @return 200 OK con la entidad actualizada, 400 si los datos no son válidos o 404 si no existe
     */
    ResponseEntity<?> update(@PathVariable ID id, @RequestBody JsonNode cambios);

    /**
     * Elimina una entidad por su identificador.
     * Mapeado a {@code DELETE /api/v1/{recurso}/{id}}.
     *
     * @param id identificador del registro a eliminar
     * @return 204 No Content si se eliminó, 404 si no existe o 409 si tiene registros asociados
     */
    ResponseEntity<?> delete(@PathVariable ID id);
}
