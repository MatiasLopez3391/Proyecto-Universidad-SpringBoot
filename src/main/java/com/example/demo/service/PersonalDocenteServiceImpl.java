package com.example.demo.service;

import com.example.demo.dto.docente.PersonalDocenteEntrada;
import com.example.demo.dto.docente.PersonalDocenteRespuesta;
import com.example.demo.model.PersonalDocente;
import com.example.demo.mapper.PersonalDocenteMapper;
import com.example.demo.repository.PersonalDocenteRepository;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio para la entidad {@link PersonalDocente}.
 *
 * <p>Extiende {@link BaseServiceImpl} heredando la lógica CRUD completa.
 * El repositorio específico se inyecta por constructor y se delega
 * a la clase padre junto con el mapper del recurso.</p>
 *
 * @author Matías López
 * @version 1.0
 * @since 2026
 * @see BaseServiceImpl
 * @see PersonalDocenteRepository
 */
@Service
public class PersonalDocenteServiceImpl
        extends BaseServiceImpl<PersonalDocente, PersonalDocenteEntrada, PersonalDocenteRespuesta, Long>
        implements PersonalDocenteService {

    /**
     * Constructor que inyecta el repositorio de {@link PersonalDocente}.
     *
     * @param repository repositorio JPA para acceso a datos de PersonalDocente
     * @param mapper     mapper de MapStruct del recurso
     */
    public PersonalDocenteServiceImpl(PersonalDocenteRepository repository, PersonalDocenteMapper mapper) {
        super(repository, mapper);
    }
}
