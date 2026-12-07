package com.example.demo.service;

import com.example.demo.model.Base;
import com.example.demo.repository.BaseRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.io.Serializable;
import java.util.List;

/**
 * Implementación abstracta y genérica del contrato {@link BaseService}.
 *
 * <p>Provee la lógica CRUD estándar reutilizable para todas las entidades.
 * Cada servicio concreto (ej. {@code EstudianteServiceImpl}) extiende esta
 * clase e inyecta su repositorio específico mediante el constructor.</p>
 *
 * <p>Todos los métodos están anotados con {@code @Transactional}: si algo
 * falla dentro de la transacción, se ejecuta un rollback automático.</p>
 *
 * <p>Los errores de acceso a datos se capturan y se relanza una
 * {@link Exception} con el mensaje original, dejando que el controlador
 * decida cómo responder al cliente HTTP.</p>
 *
 * @param <E>  tipo de la entidad, debe extender {@link Base}
 * @param <ID> tipo del identificador, generalmente {@code Long}
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseService
 * @see BaseRepository
 */
public abstract class BaseServiceImpl<E extends Base, ID extends Serializable>
        implements BaseService<E, ID> {

    /**
     * Repositorio de acceso a datos inyectado por el constructor
     * de cada subclase concreta.
     */
    protected BaseRepository<E, ID> baseRepository;

    /**
     * Constructor que recibe el repositorio específico de la entidad.
     *
     * @param baseRepository repositorio JPA de la entidad concreta
     */
    protected BaseServiceImpl(BaseRepository<E, ID> baseRepository) {
        this.baseRepository = baseRepository;
    }

    /**
     * Conversor JSON de Spring, usado para aplicar actualizaciones parciales.
     * Se inyecta por setter para no cambiar el constructor de las subclases.
     */
    protected ObjectMapper objectMapper;

    @Autowired
    public void setObjectMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public List<E> findAll() throws Exception {
        try {
            return baseRepository.findAll();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public Page<E> findAll(Pageable pageable) throws Exception {
        try {
            return baseRepository.findAll(pageable);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    /**
     * {@inheritDoc}
     * Lanza una excepción descriptiva si el {@code id} no existe.
     */
    @Override
    @Transactional
    public E findById(ID id) throws Exception {
        try {
            return baseRepository.findById(id)
                    .orElseThrow(() -> new Exception("No existe registro con id: " + id));
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    /** {@inheritDoc} */
    @Override
    @Transactional
    public E save(E entity) throws Exception {
        try {
            return baseRepository.save(entity);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    /**
     * {@inheritDoc}
     * Recupera el registro existente y le aplica solo los campos que
     * vienen en el JSON, con {@code readerForUpdating} de Jackson.
     * Así, editar desde un formulario que no muestra las relaciones
     * no las borra.
     */
    @Override
    @Transactional
    public E update(ID id, JsonNode cambios) throws Exception {
        try {
            E existing = findById(id);
            if (cambios instanceof ObjectNode objeto) {
                objeto.remove("id");
            }
            objectMapper.readerForUpdating(existing).readValue(cambios);
            return baseRepository.save(existing);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    /**
     * {@inheritDoc}
     * Verifica la existencia del registro antes de intentar eliminarlo.
     */
    @Override
    @Transactional
    public boolean delete(ID id) throws Exception {
        try {
            if (!baseRepository.existsById(id)) {
                return false;
            }
            baseRepository.deleteById(id);
            return true;
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }
}
