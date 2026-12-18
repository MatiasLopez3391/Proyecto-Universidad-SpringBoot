package com.example.demo.service;

import com.example.demo.dto.proyecto.ProyectoDeGradoEntrada;
import com.example.demo.dto.proyecto.ProyectoDeGradoRespuesta;
import com.example.demo.model.ProyectoDeGrado;
import com.example.demo.mapper.ProyectoDeGradoMapper;
import com.example.demo.repository.ProyectoDeGradoRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link ProyectoDeGrado}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre junto con el mapper del recurso.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see ProyectoDeGradoRepository
 */
@Service
public class ProyectoDeGradoServiceImpl
        extends BaseServiceImpl<ProyectoDeGrado, ProyectoDeGradoEntrada, ProyectoDeGradoRespuesta, Long>
        implements ProyectoDeGradoService {

    /**
     * Constructor que inyecta el repositorio de {@link ProyectoDeGrado}.
     *
     * @param repository repositorio JPA para acceso a datos de ProyectoDeGrado
     * @param mapper     mapper de MapStruct del recurso
     */
    public ProyectoDeGradoServiceImpl(ProyectoDeGradoRepository repository, ProyectoDeGradoMapper mapper) {
        super(repository, mapper);
    }
}
