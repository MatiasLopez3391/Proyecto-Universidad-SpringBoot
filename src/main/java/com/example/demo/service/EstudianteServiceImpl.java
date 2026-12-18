package com.example.demo.service;

import com.example.demo.dto.estudiante.EstudianteEntrada;
import com.example.demo.dto.estudiante.EstudianteRespuesta;
import com.example.demo.model.Estudiante;
import com.example.demo.mapper.EstudianteMapper;
import com.example.demo.repository.EstudianteRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link Estudiante}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre junto con el mapper del recurso.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see EstudianteRepository
 */
@Service
public class EstudianteServiceImpl
        extends BaseServiceImpl<Estudiante, EstudianteEntrada, EstudianteRespuesta, Long>
        implements EstudianteService {

    /**
     * Constructor que inyecta el repositorio de {@link Estudiante}.
     *
     * @param repository repositorio JPA para acceso a datos de Estudiante
     * @param mapper     mapper de MapStruct del recurso
     */
    public EstudianteServiceImpl(EstudianteRepository repository, EstudianteMapper mapper) {
        super(repository, mapper);
    }
}
