package com.example.demo.service;

import com.example.demo.dto.interfaz.InterfazIngresoInformacionEntrada;
import com.example.demo.dto.interfaz.InterfazIngresoInformacionRespuesta;
import com.example.demo.model.InterfazIngresoInformacion;
import com.example.demo.mapper.InterfazIngresoInformacionMapper;
import com.example.demo.repository.InterfazIngresoInformacionRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link InterfazIngresoInformacion}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre junto con el mapper del recurso.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see InterfazIngresoInformacionRepository
 */
@Service
public class InterfazIngresoInformacionServiceImpl
        extends BaseServiceImpl<InterfazIngresoInformacion, InterfazIngresoInformacionEntrada, InterfazIngresoInformacionRespuesta, Long>
        implements InterfazIngresoInformacionService {

    /**
     * Constructor que inyecta el repositorio de {@link InterfazIngresoInformacion}.
     *
     * @param repository repositorio JPA para acceso a datos de InterfazIngresoInformacion
     * @param mapper     mapper de MapStruct del recurso
     */
    public InterfazIngresoInformacionServiceImpl(InterfazIngresoInformacionRepository repository, InterfazIngresoInformacionMapper mapper) {
        super(repository, mapper);
    }
}
