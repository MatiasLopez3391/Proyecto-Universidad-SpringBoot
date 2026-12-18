package com.example.demo.service;

import com.example.demo.exception.DatosInvalidosException;
import com.example.demo.exception.EntidadEnUsoException;
import com.example.demo.exception.RecursoNoEncontradoException;
import com.example.demo.exception.ValidacionException;
import com.example.demo.model.Base;
import com.example.demo.model.BloqueaEliminacion;
import com.example.demo.model.Composicion;
import com.example.demo.repository.BaseRepository;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.EntityManager;
import jakarta.persistence.FlushModeType;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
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
        List<E> registros = baseRepository.findAll(POR_ID);
        registros.forEach(this::cargarParaRespuesta);
        return registros;
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(readOnly = true)
    public Page<E> findAll(Pageable pageable) {
        Page<E> pagina = baseRepository.findAll(ordenadoPorIdSiNoTieneOrden(pageable));
        pagina.forEach(this::cargarParaRespuesta);
        return pagina;
    }

    /**
     * {@inheritDoc}
     * Lanza {@link RecursoNoEncontradoException} (404) si el {@code id} no existe.
     */
    @Override
    @Transactional(readOnly = true)
    public E findById(ID id) {
        return cargarParaRespuesta(buscar(id));
    }

    /**
     * Orden de los listados. Sin un orden explícito, PostgreSQL devuelve las filas
     * en cualquier orden: por ejemplo, un registro editado pasa al final.
     */
    private static final Sort POR_ID = Sort.by("id");

    /** Si el pedido no indica un orden ({@code ?sort=...}), ordena por id. */
    private static Pageable ordenadoPorIdSiNoTieneOrden(Pageable pageable) {
        if (pageable.getSort().isSorted()) {
            return pageable;
        }
        return pageable.isPaged()
                ? PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), POR_ID)
                : Pageable.unpaged(POR_ID);
    }

    /** Busca un registro por id o lanza {@link RecursoNoEncontradoException} (404). */
    protected E buscar(ID id) {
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
        validarReglasPropias(entity);
        resolverRelaciones(entity);
        verificarUnoAUno(entity);
        return cargarParaRespuesta(baseRepository.save(entity));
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
        E existing = buscar(id);
        objeto.remove("id");
        try {
            objectMapper.readerForUpdating(existing).readValue(cambios);
        } catch (JacksonException e) {
            throw DatosInvalidosException.desdeJson(e);
        }
        validar(existing);
        validarReglasPropias(existing);
        resolverRelaciones(existing);
        verificarUnoAUno(existing);
        return cargarParaRespuesta(baseRepository.save(existing));
    }

    /**
     * {@inheritDoc}
     * Rechaza la eliminación si el registro todavía tiene registros asociados
     * en algún campo marcado con {@link BloqueaEliminacion}. Por ejemplo, una
     * universidad con estudiantes no se borra hasta reasignarlos o eliminarlos.
     * También revisa las partes que se eliminarían en cascada (composiciones),
     * porque borrarlas podría dejar registros huérfanos.
     * Antes de borrar, quita las referencias a la entidad que guardan sus
     * relacionadas (ver {@link #desvincular(Object)}).
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(ID id) {
        E entidad = buscar(id);
        String asociados = describirAsociados(entidad);
        if (asociados != null) {
            throw new EntidadEnUsoException("No se puede eliminar porque tiene registros asociados: "
                    + asociados + ". Reasígnalos o elimínalos primero.");
        }
        desvincular(entidad);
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
     * Punto de extensión para reglas que las anotaciones de validación no
     * pueden expresar, como que un nombre no se repita. Se ejecuta después de
     * las validaciones de las anotaciones y antes de guardar; por defecto no hace nada.
     *
     * @param entidad registro a punto de guardarse
     * @throws ValidacionException si alguna regla no se cumple
     */
    protected void validarReglasPropias(E entidad) {
    }

    /**
     * Carga, dentro de la transacción, lo que la respuesta JSON va a leer.
     *
     * <p>Con {@code spring.jpa.open-in-view=false}, la sesión de Hibernate se
     * cierra al salir del servicio, antes de que se arme el JSON. Cada
     * relación se responde como {@code {id, etiqueta}} (ver
     * {@code ReferenciasModule}), y la etiqueta puede navegar otras
     * relaciones: la de una ejecución usa el título de su proyecto. Por eso
     * se calcula acá la etiqueta del registro y la de cada relación que va
     * en la respuesta, y así Hibernate carga todo lo necesario.</p>
     *
     * @param entidad registro que se va a devolver
     * @return el mismo registro
     */
    protected E cargarParaRespuesta(E entidad) {
        entidad.getEtiqueta();
        for (Class<?> clase = Hibernate.getClass(entidad); clase != null; clase = clase.getSuperclass()) {
            for (Field campo : clase.getDeclaredFields()) {
                if (campo.isAnnotationPresent(JsonIgnore.class) || !Base.class.isAssignableFrom(tipoRelacionado(campo))) {
                    continue;
                }
                campo.setAccessible(true);
                for (Object relacionada : comoColeccion(leer(campo, entidad))) {
                    ((Base) Hibernate.unproxy(relacionada)).getEtiqueta();
                }
            }
        }
        return entidad;
    }

    /**
     * Verifica que cada relación uno a uno apunte a un registro libre.
     *
     * <p>En una relación uno a uno, por ejemplo proyecto → solución, cada
     * solución puede pertenecer a un solo proyecto (la columna es
     * {@code UNIQUE}). Si el registro elegido ya pertenece a otro, se
     * responde con un error en ese campo en lugar del error de la base.</p>
     *
     * @param entidad registro a punto de guardarse, con sus relaciones resueltas
     */
    @SuppressWarnings("unchecked") // la clase de la entidad es E
    private void verificarUnoAUno(E entidad) {
        Map<String, String> errores = new TreeMap<>();
        Class<?> claseEntidad = Hibernate.getClass(entidad);
        String nombreEntidad = entityManager.getMetamodel().entity(claseEntidad).getName();
        for (Class<?> clase = claseEntidad; clase != null; clase = clase.getSuperclass()) {
            for (Field campo : clase.getDeclaredFields()) {
                if (!campo.isAnnotationPresent(OneToOne.class) || !campo.getAnnotation(OneToOne.class).mappedBy().isEmpty()) {
                    continue;
                }
                campo.setAccessible(true);
                Object elegido = leer(campo, entidad);
                if (elegido == null) {
                    continue;
                }
                String consulta = "select e from " + nombreEntidad + " e where e." + campo.getName() + " = :elegido"
                        + (entidad.getId() != null ? " and e.id <> :id" : "");
                TypedQuery<E> query = entityManager.createQuery(consulta, (Class<E>) claseEntidad)
                        .setParameter("elegido", elegido)
                        // En una edición, no enviar a la base los cambios pendientes: provocarían
                        // el mismo error de la restricción UNIQUE que se quiere evitar.
                        .setFlushMode(FlushModeType.COMMIT)
                        .setMaxResults(1);
                if (entidad.getId() != null) {
                    query.setParameter("id", entidad.getId());
                }
                query.getResultStream().findFirst().ifPresent(otro ->
                        errores.put(campo.getName(), "ya pertenece a '" + otro.getEtiqueta() + "'"));
            }
        }
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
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
                Collection<?> registros = comoColeccion(leer(campo, objeto));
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

    /**
     * Quita las referencias a la entidad que guardan sus relacionadas en el
     * lado inverso de una relación bidireccional (el campo con {@code mappedBy}).
     *
     * <p>JPA pide mantener los dos lados de una relación bidireccional. Por
     * ejemplo, al borrar un proyecto, su solución sigue cargada en memoria y
     * su campo {@code proyectoDeGrado} apunta al proyecto borrado: desde
     * Hibernate 6.6, eso hace fallar el borrado.</p>
     *
     * <p>Se tienen en cuenta la entidad y las partes de sus {@link Composicion}
     * (que se borran con ella). Solo se tocan las referencias que guardan los
     * registros que <em>no</em> se borran: las de las partes hacia su todo se
     * conservan, porque el borrado en cascada las sigue. Las colecciones que
     * todavía no se cargaron se dejan como están: no guardan referencias en
     * memoria y cargarlas solo agregaría consultas.</p>
     *
     * @param entidad registro que se va a eliminar
     */
    private void desvincular(Object entidad) {
        Set<Object> aBorrar = Collections.newSetFromMap(new IdentityHashMap<>());
        reunirConSusPartes(Hibernate.unproxy(entidad), aBorrar);
        for (Object objeto : aBorrar) {
            for (Class<?> clase = objeto.getClass(); clase != null; clase = clase.getSuperclass()) {
                for (Field campo : clase.getDeclaredFields()) {
                    if (!esLadoDuenio(campo)) {
                        continue;
                    }
                    campo.setAccessible(true);
                    for (Object relacionada : comoColeccion(leer(campo, objeto))) {
                        if (!Hibernate.isInitialized(relacionada)) {
                            continue;
                        }
                        Object real = Hibernate.unproxy(relacionada);
                        Field inverso = ladoInverso(real.getClass(), campo);
                        if (inverso == null || aBorrar.contains(real)) {
                            continue;
                        }
                        Object referencia = leer(inverso, real);
                        if (referencia instanceof Collection<?> lista) {
                            if (Hibernate.isInitialized(lista)) {
                                lista.removeIf(elemento -> Hibernate.unproxy(elemento) == objeto);
                            }
                        } else if (referencia != null && Hibernate.unproxy(referencia) == objeto) {
                            escribir(inverso, real, null);
                        }
                    }
                }
            }
        }
    }

    /** Agrega a {@code destino} el objeto y, recursivamente, las partes de sus {@link Composicion}. */
    private void reunirConSusPartes(Object objeto, Set<Object> destino) {
        if (!destino.add(objeto)) {
            return;
        }
        for (Class<?> clase = objeto.getClass(); clase != null; clase = clase.getSuperclass()) {
            for (Field campo : clase.getDeclaredFields()) {
                if (campo.isAnnotationPresent(Composicion.class)) {
                    campo.setAccessible(true);
                    for (Object parte : comoColeccion(leer(campo, objeto))) {
                        reunirConSusPartes(Hibernate.unproxy(parte), destino);
                    }
                }
            }
        }
    }

    /** Indica si el campo es el lado dueño de una relación (el que tiene la clave foránea). */
    private static boolean esLadoDuenio(Field campo) {
        return campo.isAnnotationPresent(ManyToOne.class)
                || (campo.isAnnotationPresent(OneToOne.class) && campo.getAnnotation(OneToOne.class).mappedBy().isEmpty())
                || (campo.isAnnotationPresent(ManyToMany.class) && campo.getAnnotation(ManyToMany.class).mappedBy().isEmpty());
    }

    /**
     * Busca en una clase el lado inverso de una relación: el campo cuyo
     * {@code mappedBy} nombra al campo dueño <em>y</em> cuyo tipo es la clase
     * que declara ese campo.
     *
     * <p>Comparar solo el nombre no alcanza: {@code Soluciones} tiene dos
     * lados inversos con {@code mappedBy = "soluciones"}, uno que viene de
     * {@code ProyectoDeGrado} y otro de {@code Estudiante}.</p>
     *
     * @return el campo, accesible, o {@code null} si la relación es unidireccional
     */
    private static Field ladoInverso(Class<?> clase, Field duenio) {
        for (Class<?> actual = clase; actual != null; actual = actual.getSuperclass()) {
            for (Field campo : actual.getDeclaredFields()) {
                String mappedBy = campo.isAnnotationPresent(OneToOne.class) ? campo.getAnnotation(OneToOne.class).mappedBy()
                        : campo.isAnnotationPresent(OneToMany.class) ? campo.getAnnotation(OneToMany.class).mappedBy()
                        : campo.isAnnotationPresent(ManyToMany.class) ? campo.getAnnotation(ManyToMany.class).mappedBy()
                        : "";
                if (mappedBy.equals(duenio.getName())
                        && tipoRelacionado(campo).isAssignableFrom(duenio.getDeclaringClass())) {
                    campo.setAccessible(true);
                    return campo;
                }
            }
        }
        return null;
    }

    /** Devuelve la clase del otro extremo de una relación: el tipo del campo o el de los elementos de la colección. */
    private static Class<?> tipoRelacionado(Field campo) {
        if (Collection.class.isAssignableFrom(campo.getType())
                && campo.getGenericType() instanceof ParameterizedType generico
                && generico.getActualTypeArguments()[0] instanceof Class<?> elemento) {
            return elemento;
        }
        return campo.getType();
    }

    /** Trata un valor de relación como colección: una lista tal cual, un registro como lista de uno. */
    private static Collection<?> comoColeccion(Object valor) {
        if (valor instanceof Collection<?> lista) {
            return lista;
        }
        return valor == null ? List.of() : List.of(valor);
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
