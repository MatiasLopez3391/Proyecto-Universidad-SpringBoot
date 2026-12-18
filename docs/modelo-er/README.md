# Modelo entidad-relación

El modelo usa la notación de Elmasri y Navathe (*Fundamentals of Database Systems*, 7.ª edición, capítulo 3), que parte de la de Chen:

- rectángulos para las entidades;
- rombos con un verbo para las relaciones;
- óvalos para los atributos;
- la razón de cardinalidad escrita sobre cada línea;
- la participación total con línea doble.

Son 15 entidades, 20 relaciones y 55 atributos, contando los componentes de los compuestos. En un solo dibujo no se leerían, así que el esquema está dividido en **cuatro vistas**. Cada relación aparece en una sola vista. Cuando una relación cruza a otra vista, la entidad de allá se repite en gris y sin atributos; sus atributos están en su propia vista.

El paso siguiente, de este modelo a las tablas de PostgreSQL, está en [Modelo lógico y normalización](../modelo-logico.md).

## Notación

![Notación de Elmasri y Navathe usada en las cuatro vistas](notacion.svg)

## Vista 1 · Trabajo académico (7 relaciones)

![Vista 1: de la solución a los resultados](vista-1-trabajo-academico.svg)

## Vista 2 · Personas e instituciones (5 relaciones)

![Vista 2: el docente es el nodo central](vista-2-personas-e-instituciones.svg)

## Vista 3 · Regiones (3 relaciones)

![Vista 3: cada región presenta sus problemas y tiene sus necesidades](vista-3-regiones.svg)

## Vista 4 · Recolección de información (5 relaciones)

![Vista 4: de la universidad a la interfaz de ingreso](vista-4-recoleccion.svg)

## Decisiones de modelado

- **Claves.** Ninguna entidad tiene una clave natural confiable (dos estudiantes pueden llamarse igual), así que todas usan un `Id`. Carrera y Conocimiento tienen dos claves: `Id` y `Nombre`, que no se repite aunque cambien las mayúsculas.
- **Nombre completo** es un atributo compuesto de Estudiante y de Personal docente. En el modelo lógico se guarda como sus componentes simples, `nombre` y `apellido`, como indica la regla de Elmasri y Navathe para los compuestos.
- **Acciones disponibles** es un atributo derivado: se calcula a partir de `Estado` y no se guarda en la base.
- **Carrera y Conocimiento son entidades.** La notación permitiría modelarlos como atributos multivaluados (óvalo doble) de Universidad y de Personal docente. Son entidades porque varias universidades o varios docentes comparten el mismo valor, y un catálogo único evita variantes de escritura. Un atributo multivaluado se traduciría a una tabla `(universidad_id, carrera)` con el texto repetido en cada fila.
- **Ejecución y Resultados no son entidades débiles.** Una entidad débil no tiene clave propia, y estas sí tienen `Id`. Su dependencia de la entidad dueña se expresa con participación total: no hay ejecución sin proyecto ni resultados sin ejecución.
- **Participación.** Todas las demás relaciones tienen participación parcial: las claves foráneas aceptan `NULL`, y una universidad puede existir sin estudiantes.

## De las relaciones a las tablas

Cada relación se traduce al modelo lógico con las reglas de mapeo del capítulo 9 del libro:

- una 1:N agrega una clave foránea del lado N;
- una 1:1 agrega una clave foránea `UNIQUE`, del lado con participación total si lo hay;
- una M:N se convierte en una tabla intermedia.

| Relación | Entidades | Razón | Participación total | Se implementa con |
|---|---|---|---|---|
| IMPLEMENTA | Soluciones – Proyecto de grado | 1:1 | — | `proyecto_de_grado.soluciones_id` `UNIQUE` |
| EJECUTA | Proyecto de grado – Ejecución | 1:1 | Ejecución | `ejecucion_del_proyecto.proyecto_de_grado_id` `UNIQUE NOT NULL` |
| PRODUCE | Ejecución – Resultados | 1:1 | Resultados | `resultados.ejecucion_id` `UNIQUE NOT NULL` |
| REALIZA | Estudiante – Proyecto de grado | N:1 | — | `estudiante.proyecto_id` |
| PROPONE | Estudiante – Soluciones | M:N | — | `estudiante_solucion` |
| TUTORA | Personal docente – Estudiante | 1:N | — | `estudiante.docente_id` |
| PARTICIPA | Ejecución – Personal docente | M:N | — | `ejecucion_docente` |
| ESTUDIA_EN | Estudiante – Universidad | N:1 | — | `estudiante.universidad_id` |
| ENSEÑA_EN | Personal docente – Universidad | M:N | — | `docente_universidad` |
| OFRECE | Universidad – Carrera | M:N | — | `universidad_carrera` |
| DOMINA | Personal docente – Conocimiento | M:N | — | `docente_conocimiento` |
| CONSULTA | Personal docente – Recopilación | N:1 | — | `personal_docente.recopilacion_id` |
| ATIENDE | Universidad – Región | M:N | — | `universidad_region` |
| PRESENTA | Región – Problemas | 1:N | — | `problemas.region_id` |
| TIENE | Región – Necesidades | 1:N | — | `necesidades.region_id` |
| RECOLECTA | Universidad – Recolección | 1:N | — | `recoleccion_de_informacion.universidad_id` |
| RESUME | Recolección – Recopilación | 1:1 | — | `recopilacion.recoleccion_id` `UNIQUE` |
| SE_INGRESA | Recolección – Interfaz de ingreso | 1:1 | — | `interfaz_ingreso_informacion.recoleccion_id` `UNIQUE` |
| RELEVA | Interfaz de ingreso – Problemas | M:N | — | `problema_interfaz` |
| REGISTRA | Interfaz de ingreso – Necesidades | M:N | — | `necesidad_interfaz` |

## Cómo editar los diagramas

Cada vista es un SVG escrito a mano, sin herramientas externas. Las formas están en coordenadas fijas y los estilos en el bloque `<style>` de cada archivo, así que un cambio de texto o de cardinalidad se hace directamente en el archivo y se revisa en el diff. Si cambia el modelo, conviene actualizar en el mismo commit la vista, la tabla de arriba y el [modelo lógico](../modelo-logico.md).
