package com.example.demo.service;

import com.example.demo.exception.DatosInvalidosException;
import com.example.demo.exception.EntidadEnUsoException;
import com.example.demo.exception.RecursoNoEncontradoException;
import com.example.demo.exception.ValidacionException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.example.demo.model.Base;
import com.example.demo.model.BloqueaEliminacion;
import com.example.demo.model.Composicion;
import com.example.demo.repository.BaseRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PersistenceContext;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Implementación abstracta y genérica del contrato {@link BaseService}.
 *
 * <p>Provee la lógica CRUD estándar reutilizable para todas las entidades.
 * Cada servicio concreto (ej. {@code EstudianteServiceImpl}) extiende esta
 * clase e inyecta su repositorio específico mediante el constructor.</p>
 *
 * <p>Todos los métodos usan {@code @Transactional(rollbackFor = Exception.class)}
 * de Spring: si algo falla, incluso con una excepción comprobada, se deshacen
 * todos los cambios de la transacción.</p>
 *
 * <p>Los errores se lanzan como excepciones propias
 * ({@link RecursoNoEncontradoException}, {@link DatosInvalidosException},
 * {@link EntidadEnUsoException}) que {@code ManejadorDeErrores} traduce al
 * código HTTP correspondiente.</p>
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

    /** Validador de Bean Validation (las anotaciones @NotBlank, @Min, etc. de las entidades). */
    protected Validator validator;

    @Autowired
    public void setValidator(Validator validator) {
        this.validator = validator;
    }

    /** Acceso directo a JPA, usado para buscar las entidades relacionadas. */
    @PersistenceContext
    protected EntityManager entityManager;

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public List<E> findAll() {
        return baseRepository.findAll();
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public Page<E> findAll(Pageable pageable) {
        return baseRepository.findAll(pageable);
    }

    /**
     * {@inheritDoc}
     * Lanza {@link RecursoNoEncontradoException} (404) si el {@code id} no existe.
     */
    @Override
    @Transactional(readOnly = true)
    public E findById(ID id) {
        return baseRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe ningún registro con id " + id + "."));
    }

    /**
     * {@inheritDoc}
     * Siempre crea un registro nuevo: si el JSON trae un {@code id}, se ignora.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public E save(E entity) {
        entity.setId(null);
        validar(entity);
        resolverRelaciones(entity);
        return baseRepository.save(entity);
    }

    /**
     * {@inheritDoc}
     * Recupera el registro existente y le aplica solo los campos que
     * vienen en el JSON, con {@code readerForUpdating} de Jackson.
     * Así, editar desde un formulario que no muestra las relaciones
     * no las borra.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public E update(ID id, JsonNode cambios) {
        if (!(cambios instanceof ObjectNode objeto)) {
            throw new DatosInvalidosException("El cuerpo del pedido debe ser un objeto JSON.");
        }
        E existing = findById(id);
        objeto.remove("id");
        try {
            objectMapper.readerForUpdating(existing).readValue(cambios);
        } catch (JsonProcessingException e) {
            throw DatosInvalidosException.desdeJson(e);
        } catch (IOException e) {
            throw new DatosInvalidosException("El cuerpo del pedido no es un JSON válido.");
        }
        validar(existing);
        resolverRelaciones(existing);
        return baseRepository.save(existing);
    }

    /**
     * {@inheritDoc}
     * Rechaza la eliminación si el registro todavía tiene registros asociados
     * en algún campo marcado con {@link BloqueaEliminacion}. Por ejemplo, una
     * universidad con estudiantes no se borra hasta reasignarlos o eliminarlos.
     * También revisa las partes que se eliminarían en cascada (composiciones),
     * porque borrarlas podría dejar registros huérfanos.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(ID id) {
        E entidad = findById(id);
        String asociados = describirAsociados(entidad);
        if (asociados != null) {
            throw new EntidadEnUsoException("No se puede eliminar porque tiene registros asociados: "
                    + asociados + ". Reasígnalos o elimínalos primero.");
        }
        try {
            baseRepository.delete(entidad);
            baseRepository.flush();
        } catch (DataIntegrityViolationException e) {
            // Red de seguridad: una relación sin @BloqueaEliminacion que la base rechaza.
            throw new EntidadEnUsoException("No se puede eliminar porque otros registros lo usan.");
        }
    }

    /**
     * Verifica las reglas de validación de la entidad.
     *
     * <p>Se valida acá y no con {@code @Valid} en el controlador porque una
     * edición recibe solo algunos campos: las reglas se comprueban sobre la
     * entidad ya combinada con los valores que tenía.</p>
     *
     * @param entidad registro a punto de guardarse
     * @throws ValidacionException con el mensaje de cada campo inválido
     */
    private void validar(E entidad) {
        Set<ConstraintViolation<E>> violaciones = validator.validate(entidad);
        if (violaciones.isEmpty()) {
            return;
        }
        Map<String, String> errores = new TreeMap<>();
        for (ConstraintViolation<E> violacion : violaciones) {
            errores.merge(violacion.getPropertyPath().toString(), violacion.getMessage(), (a, b) -> a + "; " + b);
        }
        throw new ValidacionException(errores);
    }

    /**
     * Reemplaza las relaciones recibidas en el JSON por las entidades reales.
     *
     * <p>El frontend envía cada relación como {@code {"id": 2}}. Este método
     * busca esa entidad en la base para guardarla bien y devolverla con su
     * etiqueta. Si el id no existe, lanza un error claro en lugar del error
     * de clave foránea de la base.</p>
     *
     * @param entidad registro a punto de guardarse
     */
    private void resolverRelaciones(Object entidad) {
        for (Class<?> clase = entidad.getClass(); clase != null; clase = clase.getSuperclass()) {
            for (Field campo : clase.getDeclaredFields()) {
                boolean individual = campo.isAnnotationPresent(ManyToOne.class)
                        || (campo.isAnnotationPresent(OneToOne.class)
                            && campo.getAnnotation(OneToOne.class).mappedBy().isEmpty());
                boolean multiple = campo.isAnnotationPresent(ManyToMany.class)
                        && campo.getAnnotation(ManyToMany.class).mappedBy().isEmpty();
                if (!individual && !multiple) {
                    continue;
                }
                campo.setAccessible(true);
                Object valor = leer(campo, entidad);
                if (valor == null) {
                    continue;
                }
                if (individual) {
                    escribir(campo, entidad, buscarRelacionada(campo, valor, campo.getType()));
                } else {
                    Class<?> tipoElemento = (Class<?>) ((ParameterizedType) campo.getGenericType())
                            .getActualTypeArguments()[0];
                    List<Object> resueltas = new ArrayList<>();
                    for (Object elemento : (Collection<?>) valor) {
                        resueltas.add(buscarRelacionada(campo, elemento, tipoElemento));
                    }
                    escribir(campo, entidad, resueltas);
                }
            }
        }
    }

    /** Devuelve la entidad real para una referencia recibida como {@code {"id": n}}. */
    private Object buscarRelacionada(Field campo, Object referencia, Class<?> tipo) {
        if (entityManager.contains(referencia)) {
            return referencia;
        }
        String nombreCampo = campo.getName().replaceAll("([a-z])([A-Z])", "$1 $2").toLowerCase();
        Long id = ((Base) referencia).getId();
        if (id == null) {
            throw new DatosInvalidosException("Falta el id en el campo " + nombreCampo + ".");
        }
        Object encontrada = entityManager.find(tipo, id);
        if (encontrada == null) {
            throw new DatosInvalidosException("No existe el registro con id " + id + " indicado en el campo " + nombreCampo + ".");
        }
        return encontrada;
    }

    /**
     * Describe los registros asociados que impiden eliminar la entidad.
     *
     * @param entidad registro que se quiere eliminar
     * @return un texto como {@code "2 estudiantes y 1 docente"}, o
     *         {@code null} si no tiene registros asociados
     */
    private String describirAsociados(E entidad) {
        List<String> partes = listarAsociados(entidad, "");
        if (partes.isEmpty()) {
            return null;
        }
        if (partes.size() == 1) {
            return partes.get(0);
        }
        return String.join(", ", partes.subList(0, partes.size() - 1)) + " y " + partes.get(partes.size() - 1);
    }

    /**
     * Cuenta los registros asociados en los campos marcados con
     * {@link BloqueaEliminacion} y repite la revisión en las partes que se
     * eliminan con la entidad ({@link Composicion}).
     *
     * @param entidad registro a revisar
     * @param sufijo  texto que indica de qué parte vienen, por ejemplo
     *                {@code " en su ejecución del proyecto"}
     */
    private List<String> listarAsociados(Object entidad, String sufijo) {
        Object objeto = Hibernate.unproxy(entidad);
        List<String> partes = new ArrayList<>();
        for (Class<?> clase = objeto.getClass(); clase != null; clase = clase.getSuperclass()) {
            for (Field campo : clase.getDeclaredFields()) {
                BloqueaEliminacion regla = campo.getAnnotation(BloqueaEliminacion.class);
                Composicion composicion = campo.getAnnotation(Composicion.class);
                if (regla == null && composicion == null) {
                    continue;
                }
                campo.setAccessible(true);
                Object valor = leer(campo, objeto);
                Collection<?> registros = valor instanceof Collection<?> lista ? lista
                        : (valor == null ? List.of() : List.of(valor));
                if (regla != null && !registros.isEmpty()) {
                    int cantidad = registros.size();
                    String nombre = cantidad == 1 || regla.plural().isEmpty() ? regla.singular() : regla.plural();
                    partes.add(cantidad + " " + nombre + sufijo);
                }
                if (composicion != null) {
                    for (Object parte : registros) {
                        partes.addAll(listarAsociados(parte, " en su " + composicion.value()));
                    }
                }
            }
        }
        return partes;
    }

    /** Lee un campo por reflexión; los campos de las entidades siempre son accesibles. */
    private static Object leer(Field campo, Object objeto) {
        try {
            return campo.get(objeto);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("No se pudo leer el campo " + campo.getName(), e);
        }
    }

    /** Escribe un campo por reflexión. */
    private static void escribir(Field campo, Object objeto, Object valor) {
        try {
            campo.set(objeto, valor);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("No se pudo escribir el campo " + campo.getName(), e);
        }
    }
}
