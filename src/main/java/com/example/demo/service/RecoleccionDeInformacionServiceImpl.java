package com.example.demo.service;

import com.example.demo.dto.recoleccion.RecoleccionDeInformacionEntrada;
import com.example.demo.dto.recoleccion.RecoleccionDeInformacionRespuesta;
import com.example.demo.model.RecoleccionDeInformacion;
import com.example.demo.mapper.RecoleccionDeInformacionMapper;
import com.example.demo.repository.RecoleccionDeInformacionRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link RecoleccionDeInformacion}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre junto con el mapper del recurso.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see RecoleccionDeInformacionRepository
 */
@Service
public class RecoleccionDeInformacionServiceImpl
        extends BaseServiceImpl<RecoleccionDeInformacion, RecoleccionDeInformacionEntrada, RecoleccionDeInformacionRespuesta, Long>
        implements RecoleccionDeInformacionService {

    /**
     * Constructor que inyecta el repositorio de {@link RecoleccionDeInformacion}.
     *
     * @param repository repositorio JPA para acceso a datos de RecoleccionDeInformacion
     * @param mapper     mapper de MapStruct del recurso
     */
    public RecoleccionDeInformacionServiceImpl(RecoleccionDeInformacionRepository repository, RecoleccionDeInformacionMapper mapper) {
        super(repository, mapper);
    }
}
