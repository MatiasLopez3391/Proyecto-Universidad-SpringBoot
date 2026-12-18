package com.example.demo.service;

import com.example.demo.dto.recopilacion.RecopilacionEntrada;
import com.example.demo.dto.recopilacion.RecopilacionRespuesta;
import com.example.demo.model.Recopilacion;
import com.example.demo.mapper.RecopilacionMapper;
import com.example.demo.repository.RecopilacionRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link Recopilacion}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre junto con el mapper del recurso.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see RecopilacionRepository
 */
@Service
public class RecopilacionServiceImpl
        extends BaseServiceImpl<Recopilacion, RecopilacionEntrada, RecopilacionRespuesta, Long>
        implements RecopilacionService {

    /**
     * Constructor que inyecta el repositorio de {@link Recopilacion}.
     *
     * @param repository repositorio JPA para acceso a datos de Recopilacion
     * @param mapper     mapper de MapStruct del recurso
     */
    public RecopilacionServiceImpl(RecopilacionRepository repository, RecopilacionMapper mapper) {
        super(repository, mapper);
    }
}
