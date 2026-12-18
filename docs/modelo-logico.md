# Modelo lógico y normalización

Es el esquema relacional que crean las migraciones de Flyway (`src/main/resources/db/migration`), hasta la V7. Sale del [modelo entidad-relación](modelo-er/README.md) con las reglas de mapeo que se explican allí.

## Tablas

**Negrita** = clave primaria; → = clave foránea; `!` = `NOT NULL`. Los textos son `VARCHAR(255)`.

### Entidades

| Tabla | Columnas | Restricciones |
|---|---|---|
| `universidad` | **id**, cuna_del_conocimiento!, es_publica! | |
| `carrera` | **id**, nombre! | nombre único sin distinguir mayúsculas: índice único sobre `lower(nombre)` |
| `conocimiento` | **id**, nombre! | nombre único sin distinguir mayúsculas: índice único sobre `lower(nombre)` |
| `region` | **id**, aspectos_socio_culturales, nivel_grupal, nivel_personal, parte_especifica_del_pais! | |
| `soluciones` | **id**, alternativas! | |
| `proyecto_de_grado` | **id**, titulo!, objetivo, alcance, costo!, tiempo_de_realizacion!, viabilidad!, plan_de_proyecto, soluciones_id → soluciones | `UNIQUE (soluciones_id)`; `CHECK`: costo ≥ 0, tiempo_de_realizacion ≥ 1, viabilidad entre 1 y 10 |
| `ejecucion_del_proyecto` | **id**, estado!, recursos_disponibles!, proyecto_de_grado_id! → proyecto_de_grado | `UNIQUE (proyecto_de_grado_id)`; `CHECK`: estado es uno de PENDIENTE, EN_CURSO, PAUSADO, FINALIZADO o CANCELADO; recursos_disponibles ≥ 0 |
| `resultados` | **id**, implementacion_finalizada!, efectos_positivosynegativos!, medidas_de_satisfaccion_de_diferentes_aspectos!, ejecucion_id! → ejecucion_del_proyecto | `UNIQUE (ejecucion_id)`; `CHECK`: las dos medidas entre 1 y 10 |
| `personal_docente` | **id**, nombre!, apellido!, experiencia, trayectoria!, recopilacion_id → recopilacion | `CHECK`: trayectoria ≥ 0; índice en recopilacion_id |
| `estudiante` | **id**, nombre!, apellido!, aspiranteagrado!, universidad_id → universidad, docente_id → personal_docente, proyecto_id → proyecto_de_grado | índices en las tres claves foráneas |
| `recoleccion_de_informacion` | **id**, datos_de_los_afectados!, datos_de_los_directamente_interesados, universidad_id → universidad | índice en universidad_id |
| `recopilacion` | **id**, datos_mayor_favorabilidad, datos_mayor_urgencia!, recoleccion_id → recoleccion_de_informacion | `UNIQUE (recoleccion_id)` |
| `interfaz_ingreso_informacion` | **id**, comentarios_abiertos_en_linea, formulario_en_linea, plataforma_de_software!, recoleccion_id → recoleccion_de_informacion | `UNIQUE (recoleccion_id)` |
| `problemas` | **id**, definir!, region_id → region | índice en region_id |
| `necesidades` | **id**, definir!, region_id → region | índice en region_id |

Los `NOT NULL` de las columnas de texto coinciden con los `@NotBlank` de los DTOs de entrada, y los `CHECK` con sus `@Min` y `@Max`. Así las reglas valen también para un `INSERT` directo, no solo para los datos que entran por la API. Los dos `NOT NULL` en claves foráneas (`proyecto_de_grado_id` y `ejecucion_id`) son la participación total del modelo entidad-relación.

### Tablas intermedias (M:N)

Todas tienen una clave primaria compuesta por sus dos columnas. Esa clave ya sirve de índice para buscar por la primera columna; para buscar por la segunda, cada tabla tiene un índice propio (migración V7).

| Tabla | Clave primaria | Índice de la segunda columna |
|---|---|---|
| `universidad_carrera` | **(universidad_id → universidad, carrera_id → carrera)** | carrera_id |
| `docente_conocimiento` | **(docente_id → personal_docente, conocimiento_id → conocimiento)** | conocimiento_id |
| `universidad_region` | **(universidad_id → universidad, region_id → region)** | region_id |
| `docente_universidad` | **(docente_id → personal_docente, universidad_id → universidad)** | universidad_id |
| `ejecucion_docente` | **(ejecucion_id → ejecucion_del_proyecto, docente_id → personal_docente)** | docente_id |
| `estudiante_solucion` | **(estudiante_id → estudiante, solucion_id → soluciones)** | solucion_id |
| `problema_interfaz` | **(problema_id → problemas, interfaz_id → interfaz_ingreso_informacion)** | interfaz_id |
| `necesidad_interfaz` | **(necesidad_id → necesidades, interfaz_id → interfaz_ingreso_informacion)** | interfaz_id |

## Normalización hasta la cuarta forma normal

Notación: `X → Y` es una dependencia funcional (conocido X, hay un único Y). `X ↠ Y` es una dependencia multivaluada (conocido X, hay un conjunto de valores de Y que no depende del resto de las columnas).

El esquema cumple las cinco formas normales. Dos de ellas no se cumplían antes de la migración V6; abajo se cuenta qué cambió.

| Forma normal | Se cumple | Qué la garantiza |
|---|---|---|
| 1FN | Sí | Ninguna columna guarda listas; carreras y conocimientos son catálogos (V6) |
| 2FN | Sí | Las entidades tienen clave simple y las tablas M:N no tienen columnas fuera de la clave |
| 3FN | Sí | No hay dependencias transitivas; se quitó `estudiante.ejecucion_id` (V6) |
| FNBC | Sí | Todo determinante es una clave candidata |
| 4FN | Sí | Cada hecho multivaluado tiene su propia tabla |

### 1FN: cada celda guarda un solo valor

Antes de la V6, dos columnas guardaban listas separadas por comas: `universidad.diferentes_carreras` (por ejemplo, "Medicina, Derecho, Ingeniería") y `personal_docente.conocimiento` (por ejemplo, "Base de datos, SQL, Data Mining"). Con una lista en una celda no se puede preguntar "qué universidades tienen Medicina" sin buscar texto, y nada impide escribir "Medicina" y "medicina" como si fueran dos carreras.

La V6 creó los catálogos `carrera` y `conocimiento`, con nombre único sin distinguir mayúsculas, y las relaciones `universidad_carrera` y `docente_conocimiento`. Separó el texto existente con `regexp_split_to_table`, cargó los nombres sin repetir, creó los pares y recién entonces borró las columnas viejas.

Otros campos descriptivos quedan como texto a propósito: `plataforma_de_software` ("Moodle + Google Workspace"), `experiencia`, `alternativas` y similares. La aplicación los lee enteros y nunca filtra ni cuenta por una parte de ellos, así que para este dominio son valores atómicos. Si algún día hiciera falta saber "qué interfaces usan Slack", esa columna recibiría el mismo tratamiento.

### 2FN: nada depende de una parte de la clave

Solo puede fallar con claves compuestas. Las 15 entidades tienen una clave simple (`id`), así que no tienen partes. Las 8 tablas M:N tienen clave compuesta, pero ninguna columna fuera de la clave, así que no hay nada que pueda depender de una parte.

### 3FN: nada depende de otra columna que no es clave

Antes de la V6, `estudiante` guardaba una cadena de dependencias:

- `estudiante.id → ejecucion_id` (cada estudiante tenía una ejecución);
- `ejecucion_id → proyecto_id` (cada ejecución es de un único proyecto, y la columna es `UNIQUE`).

`id → ejecucion_id → proyecto_id` es una dependencia transitiva: el mismo hecho quedaba guardado dos veces, y la base permitía un estudiante con el proyecto 1 y la ejecución del proyecto 2.

La V6 borró `estudiante.ejecucion_id`. La ejecución de un estudiante se obtiene ahora por su proyecto (estudiante → proyecto → ejecución), y la API la sigue mostrando como un dato de solo lectura. Antes de borrar la columna, la migración verifica que no haya estudiantes inconsistentes; si los encuentra, se detiene con un mensaje que explica qué corregir, así no se pierde un dato sin aviso.

En el resto de las tablas, cada columna depende solo de `id`. Las claves foráneas únicas de las relaciones 1:1 (`soluciones_id`, `proyecto_de_grado_id`, `ejecucion_id` en resultados y los dos `recoleccion_id`) son claves candidatas, así que las dependencias que generan están permitidas.

### FNBC: todo determinante es una clave candidata

Los únicos determinantes del esquema son `id`, las claves foráneas únicas recién nombradas y `nombre` en los dos catálogos. Todos son claves candidatas.

### 4FN: hechos multivaluados independientes, en tablas separadas

Una tabla viola la 4FN cuando mezcla dos listas independientes sobre la misma cosa. Un ejemplo de lo que **no** hay que hacer sería una sola tabla `universidad_region_carrera (universidad, region, carrera)`. Ahí `universidad ↠ region` y `universidad ↠ carrera` son independientes: cada región se repetiría con cada carrera, y agregar una carrera obligaría a insertar una fila por región.

El esquema evita ese caso porque cada lista tiene su propia tabla:

| Entidad | Hechos multivaluados independientes | Tablas |
|---|---|---|
| Universidad | regiones, carreras, docentes | `universidad_region`, `universidad_carrera`, `docente_universidad` |
| Personal docente | universidades, conocimientos, ejecuciones | `docente_universidad`, `docente_conocimiento`, `ejecucion_docente` |
| Interfaz de ingreso | problemas, necesidades | `problema_interfaz`, `necesidad_interfaz` |

En una tabla de dos columnas que forman la clave, la única dependencia multivaluada posible es la trivial (`X ↠ Y` con X e Y cubriendo todas las columnas), así que las ocho tablas M:N cumplen la 4FN. Y desde la V6 las entidades no guardan listas. El esquema queda en **cuarta forma normal**.

## Cómo comprobarlo

- `NormalizacionTest` verifica los catálogos, la ejecución derivada del estudiante y las restricciones de la base.
- `ConsultasTest` verifica que la cantidad de consultas de cada listado no crezca con las filas.
