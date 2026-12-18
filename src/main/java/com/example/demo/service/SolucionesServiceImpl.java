package com.example.demo.service;

import com.example.demo.dto.solucion.SolucionesEntrada;
import com.example.demo.dto.solucion.SolucionesRespuesta;
import com.example.demo.model.Soluciones;
import com.example.demo.mapper.SolucionesMapper;
import com.example.demo.repository.SolucionesRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link Soluciones}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre junto con el mapper del recurso.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see SolucionesRepository
 */
@Service
public class SolucionesServiceImpl
        extends BaseServiceImpl<Soluciones, SolucionesEntrada, SolucionesRespuesta, Long>
        implements SolucionesService {

    /**
     * Constructor que inyecta el repositorio de {@link Soluciones}.
     *
     * @param repository repositorio JPA para acceso a datos de Soluciones
     * @param mapper     mapper de MapStruct del recurso
     */
    public SolucionesServiceImpl(SolucionesRepository repository, SolucionesMapper mapper) {
        super(repository, mapper);
    }
}
