package com.example.demo.service;

import com.example.demo.dto.resultado.ResultadosEntrada;
import com.example.demo.dto.resultado.ResultadosRespuesta;
import com.example.demo.model.Resultados;
import com.example.demo.mapper.ResultadosMapper;
import com.example.demo.repository.ResultadosRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link Resultados}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre junto con el mapper del recurso.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see ResultadosRepository
 */
@Service
public class ResultadosServiceImpl
        extends BaseServiceImpl<Resultados, ResultadosEntrada, ResultadosRespuesta, Long>
        implements ResultadosService {

    /**
     * Constructor que inyecta el repositorio de {@link Resultados}.
     *
     * @param repository repositorio JPA para acceso a datos de Resultados
     * @param mapper     mapper de MapStruct del recurso
     */
    public ResultadosServiceImpl(ResultadosRepository repository, ResultadosMapper mapper) {
        super(repository, mapper);
    }
}
