package com.example.demo.service;

import com.example.demo.dto.problema.ProblemasEntrada;
import com.example.demo.dto.problema.ProblemasRespuesta;
import com.example.demo.model.Problemas;
import com.example.demo.mapper.ProblemasMapper;
import com.example.demo.repository.ProblemasRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link Problemas}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre junto con el mapper del recurso.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see ProblemasRepository
 */
@Service
public class ProblemasServiceImpl
        extends BaseServiceImpl<Problemas, ProblemasEntrada, ProblemasRespuesta, Long>
        implements ProblemasService {

    /**
     * Constructor que inyecta el repositorio de {@link Problemas}.
     *
     * @param repository repositorio JPA para acceso a datos de Problemas
     * @param mapper     mapper de MapStruct del recurso
     */
    public ProblemasServiceImpl(ProblemasRepository repository, ProblemasMapper mapper) {
        super(repository, mapper);
    }
}
