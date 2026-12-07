package com.example.demo.service;

import com.example.demo.exception.EntidadEnUsoException;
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
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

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
 * <p>Los errores de acceso a datos se capturan y se relanza una
 * {@link Exception} con el mensaje original, dejando que el controlador
 * decida cómo responder al cliente HTTP.</p>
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

    /** Acceso directo a JPA, usado para buscar las entidades relacionadas. */
    @PersistenceContext
    protected EntityManager entityManager;

    /** {@inheritDoc} */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<E> findAll() throws Exception {
        try {
            return baseRepository.findAll();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Page<E> findAll(Pageable pageable) throws Exception {
        try {
            return baseRepository.findAll(pageable);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    /**
     * {@inheritDoc}
     * Lanza una excepción descriptiva si el {@code id} no existe.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public E findById(ID id) throws Exception {
        try {
            return baseRepository.findById(id)
                    .orElseThrow(() -> new Exception("No existe registro con id: " + id));
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public E save(E entity) throws Exception {
        try {
            resolverRelaciones(entity);
            return baseRepository.save(entity);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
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
    public E update(ID id, JsonNode cambios) throws Exception {
        try {
            E existing = findById(id);
            if (cambios instanceof ObjectNode objeto) {
                objeto.remove("id");
            }
            objectMapper.readerForUpdating(existing).readValue(cambios);
            resolverRelaciones(existing);
            return baseRepository.save(existing);
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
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
    public boolean delete(ID id) throws Exception {
        try {
            E entidad = baseRepository.findById(id).orElse(null);
            if (entidad == null) {
                return false;
            }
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
            return true;
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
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
    private void resolverRelaciones(Object entidad) throws Exception {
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
                Object valor = campo.get(entidad);
                if (valor == null) {
                    continue;
                }
                if (individual) {
                    campo.set(entidad, buscarRelacionada(campo, valor, campo.getType()));
                } else {
                    Class<?> tipoElemento = (Class<?>) ((ParameterizedType) campo.getGenericType())
                            .getActualTypeArguments()[0];
                    List<Object> resueltas = new ArrayList<>();
                    for (Object elemento : (Collection<?>) valor) {
                        resueltas.add(buscarRelacionada(campo, elemento, tipoElemento));
                    }
                    campo.set(entidad, resueltas);
                }
            }
        }
    }

    /** Devuelve la entidad real para una referencia recibida como {@code {"id": n}}. */
    private Object buscarRelacionada(Field campo, Object referencia, Class<?> tipo) throws Exception {
        if (entityManager.contains(referencia)) {
            return referencia;
        }
        String nombreCampo = campo.getName().replaceAll("([a-z])([A-Z])", "$1 $2").toLowerCase();
        Long id = ((Base) referencia).getId();
        if (id == null) {
            throw new Exception("Falta el id en el campo " + nombreCampo + ".");
        }
        Object encontrada = entityManager.find(tipo, id);
        if (encontrada == null) {
            throw new Exception("No existe el registro con id " + id + " indicado en el campo " + nombreCampo + ".");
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
    private String describirAsociados(E entidad) throws IllegalAccessException {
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
    private List<String> listarAsociados(Object entidad, String sufijo) throws IllegalAccessException {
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
                Object valor = campo.get(objeto);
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

}
