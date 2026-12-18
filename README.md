# Sistema Universidad — Spring Boot + React

[![CI](https://github.com/MatiasLopez3391/Proyecto-Universidad-SpringBoot/actions/workflows/ci.yml/badge.svg)](https://github.com/MatiasLopez3391/Proyecto-Universidad-SpringBoot/actions/workflows/ci.yml)

Sistema de gestión académica universitaria desarrollado como proyecto integrador para la materia **Programación Orientada a Objetos** en el ITU Mendoza.

---

## Tecnologías utilizadas

| Capa | Tecnología |
|---|---|
| Backend | Java 21 · Spring Boot 4.2 · Hibernate 7 · Spring Data JPA · Jackson 3 · MapStruct 1.6 · Spring Security 7 |
| Base de datos | PostgreSQL 16 (Docker) · Flyway |
| Build | Gradle 9.9 |
| Frontend | React 19 · Vite 8 · Axios · Firebase Authentication (inicio de sesión con Google) |
| Estilos | CSS Variables · Google Fonts (Cormorant Garamond + Jost) |
| IDE | IntelliJ IDEA 2026.1.1 |

---

## Estructura del proyecto

```
universidad-springboot/
├── src/main/java/com/example/demo/
│   ├── UniversidadApplication.java     # Punto de entrada Spring Boot
│   ├── config/                         # Seguridad: validación de los tokens de Firebase y permisos
│   ├── dto/                            # Formato de la API: un record de entrada y uno de respuesta por recurso
│   ├── mapper/                         # Conversiones entidad ↔ DTO (MapStruct, generadas al compilar)
│   ├── exception/                      # Excepciones propias (EntidadEnUsoException)
│   ├── model/                          # 15 entidades JPA
│   │   ├── Base.java                   # Clase base con @Id autogenerado
│   │   ├── Universidad.java
│   │   ├── Estudiante.java
│   │   ├── PersonalDocente.java
│   │   ├── ProyectoDeGrado.java
│   │   ├── EjecucionDelProyecto.java
│   │   ├── Soluciones.java
│   │   ├── Resultados.java
│   │   ├── Region.java
│   │   ├── Problemas.java
│   │   ├── Necesidades.java
│   │   ├── RecoleccionDeInformacion.java
│   │   ├── Recopilacion.java
│   │   ├── InterfazIngresoInformacion.java
│   │   ├── Catalogo.java               # Base de los catálogos: un nombre único
│   │   ├── Carrera.java
│   │   └── Conocimiento.java
│   ├── repository/                     # 15 interfaces JPA (CRUD automático)
│   ├── service/                        # Interfaces + implementaciones de servicio
│   └── controller/                     # Controladores REST
├── src/main/resources/
│   ├── application.properties          # Conexión a PostgreSQL, Flyway, JPA, servidor
│   └── db/
│       ├── migration/                  # Esquema versionado (V1__esquema_inicial.sql)
│       └── datos-ejemplo/              # Datos de prueba (V2__datos_de_ejemplo.sql)
├── docs/                               # Modelo de datos
│   ├── modelo-er/                      # Modelo entidad-relación: 4 vistas en SVG y su notación
│   └── modelo-logico.md                # Tablas, restricciones y normalización hasta 4FN
├── docker-compose.yml                  # PostgreSQL para desarrollo local
└── frontend/                           # Aplicación React (Vite)
    ├── index.html
    └── src/
        ├── main.jsx
        ├── App.jsx                     # Shell principal + estilos globales
        ├── firebase.js                 # Conexión con Firebase (datos en .env.local)
        ├── auth/
        │   └── SesionContext.jsx       # Estado de la sesión: usuario, permisos, iniciar y cerrar
        ├── components/
        │   ├── Landing.jsx             # Pantalla inicial con frases filosóficas
        │   ├── Login.jsx               # Botón "Continuar con Google"
        │   └── GenericCRUD.jsx         # Componente CRUD reutilizable
        └── services/
            └── api.js                  # Servicios Axios por entidad; agrega el token a cada pedido
```

---

## Cómo ejecutar el proyecto

### Requisitos previos

- JDK 21
- Node.js 24.12 o más (24 o 26 LTS): Firebase 13 no admite versiones anteriores
- Docker (con Docker Compose)
- IntelliJ IDEA (recomendado)

### Base de datos

```bash
# Desde la raíz del proyecto
docker compose up -d
```

Levanta PostgreSQL 16 en `localhost:5432` (base, usuario y contraseña: `universidad`). Los datos se guardan en un volumen de Docker y se conservan al reiniciar. Para empezar desde cero: `docker compose down -v`.

### Inicio de sesión con Google (Firebase)

Para usar la aplicación hay que iniciar sesión con una cuenta de Google. El inicio de sesión lo maneja [Firebase Authentication](https://firebase.google.com/docs/auth), así que hace falta un proyecto de Firebase (es gratis y se crea una sola vez):

1. En la [consola de Firebase](https://console.firebase.google.com/), crear un proyecto. Google Analytics no hace falta.
2. **Authentication → Método de acceso:** activar **Google** y elegir un correo de asistencia.
3. **Authentication → Configuración → Dominios autorizados:** `localhost` ya está. Si se publica el frontend, agregar su dominio.
4. **Configuración del proyecto → Tus apps:** agregar una **app web** (sin Hosting). Firebase muestra un bloque `firebaseConfig`; esos valores van en `frontend/.env.local` (ver [Frontend](#frontend)).
5. Anotar el **id del proyecto** (está en la misma página) para el backend.

### Backend

El backend necesita dos variables de entorno:

| Variable | Valor |
|---|---|
| `FIREBASE_PROJECT_ID` | El id del proyecto de Firebase. Sin ella, la aplicación no arranca y lo explica en el log. |
| `APP_ADMINS` | Los correos que pueden crear, editar y borrar, separados por comas. El resto de las cuentas solo puede leer. |

```bash
# Linux o macOS
FIREBASE_PROJECT_ID=mi-proyecto APP_ADMINS=yo@gmail.com ./gradlew bootRun
```

```powershell
# Windows (PowerShell)
$env:FIREBASE_PROJECT_ID="mi-proyecto"; $env:APP_ADMINS="yo@gmail.com"; ./gradlew bootRun
```

En IntelliJ IDEA, las mismas variables van en la configuración de ejecución (*Edit Configurations → Environment variables*).

Al arrancar, Flyway crea las tablas y carga los datos de ejemplo. El servidor queda disponible en `http://localhost:8080`.

Para usar otra base de datos, definir las variables `DB_URL`, `DB_USUARIO` y `DB_CLAVE`. Para no cargar los datos de ejemplo: `FLYWAY_LOCATIONS=classpath:db/migration`.

Para ver cada consulta SQL que ejecuta Hibernate, y cuántas hace cada operación, usar el perfil `dev`:

```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```

PostgreSQL registra toda consulta que tarde más de 200 ms: `docker compose logs postgres | grep duration`.

### Frontend

Primero, los datos del proyecto de Firebase: copiar `frontend/.env.example` a `frontend/.env.local` y completarlo con los valores de `firebaseConfig` (paso 4 de arriba). `.env.local` no se sube al repositorio.

```bash
cd frontend
npm install
npm run dev
```

La aplicación React queda disponible en `http://localhost:3000`. Sin sesión solo se ve la pantalla de inicio, con el botón **Continuar con Google**. Una cuenta que está en `APP_ADMINS` ve los botones para crear, editar y borrar; las demás solo pueden consultar.

Si después de elegir la cuenta aparece *"La sesión venció o no es válida"*, revisar que `FIREBASE_PROJECT_ID` del backend sea el mismo proyecto que `VITE_FIREBASE_PROJECT_ID` del frontend.

### Tests

```bash
./gradlew test
```

No hace falta Docker, tener la base levantada ni un proyecto de Firebase: los tokens de las pruebas se simulan y ninguna llama a Google. Las pruebas de integración usan un PostgreSQL 16 embebido, con las mismas migraciones de Flyway y los datos de ejemplo. La base vuelve a su estado inicial después de cada prueba.

| Tipo | Clases | Qué verifica |
|---|---|---|
| Capa web | `ManejadorDeErroresTest` | Códigos HTTP y formato RFC 9457 de cada error, con el servicio simulado |
| Unitarias | `MergePatchTest`, `DatosInvalidosExceptionTest`, `ValidacionDeTokensTest` | Los ejemplos del RFC 7396, la traducción de los errores de lectura del JSON y qué tokens se aceptan (emisor, audiencia, vencimiento, correo verificado, proveedor Google) y quién es administrador |
| Seguridad | `SeguridadTest`, `SeguridadSinGoogleTest` | Sin sesión 401, sin permiso 403, quién puede leer y escribir, `GET /sesion`, y 503 si no se pueden verificar los tokens |
| Integración | `EdicionTest`, `EliminacionTest`, `ValidacionTest`, `SerializacionTest`, `EjecucionEstadoTest`, `RelacionesTest`, `NormalizacionTest`, `ModeloTest` | La aplicación completa contra PostgreSQL: relaciones, borrado seguro, composiciones, validaciones, estados, modelo normalizado y formato de las respuestas |
| Rendimiento | `ConsultasTest` | Que ningún listado haga más consultas al crecer las filas (problema N+1) y que todas las claves foráneas tengan índice |

GitHub Actions ejecuta los tests y compila el frontend en cada `push` (ver `.github/workflows/ci.yml`).

---

## API REST — Endpoints disponibles

Cada pedido necesita el ID token de Firebase de la cuenta que inició sesión, en la cabecera `Authorization: Bearer <token>` (el frontend lo agrega solo):

- `GET`: cualquier cuenta de Google con sesión.
- `POST`, `PATCH` y `DELETE`: solo las cuentas de `APP_ADMINS`.
- `GET /api/v1/sesion` devuelve quién hizo el pedido: `{"correo": "...", "nombre": "...", "administrador": true}`.

Para probar la API con `curl`, se puede copiar el token de la cabecera `Authorization` de cualquier pedido a `/api` en las herramientas de desarrollo del navegador (pestaña *Network*). Dura una hora.

Todos los recursos siguen el mismo patrón bajo `/api/v1/`:

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/v1/{recurso}` | Listar todos |
| GET | `/api/v1/{recurso}/page?page=0&size=10` | Listar paginado: `{content, page}`, ordenado por `id` salvo que se indique `sort` |
| GET | `/api/v1/{recurso}/{id}` | Obtener por ID |
| POST | `/api/v1/{recurso}` | Crear nuevo: responde 201 con la URL del registro en `Location` (el `id` del cuerpo se ignora) |
| PATCH | `/api/v1/{recurso}/{id}` | Modificar solo los campos enviados (ver abajo) |
| DELETE | `/api/v1/{recurso}/{id}` | Eliminar |

### Editar un registro: `PATCH`

Las ediciones usan `PATCH` con la semántica de [JSON Merge Patch (RFC 7396)](https://www.rfc-editor.org/rfc/rfc7396): el cuerpo es el mismo JSON del recurso, pero solo con los campos que cambian.

- Un campo que no viene en el cuerpo **no cambia**.
- Un campo en `null` **se borra**: si es obligatorio, responde 400; si es una relación, se desvincula.
- Una lista (por ejemplo, `docentes`) **se reemplaza completa**.
- Los campos calculados que devuelve la API (`etiqueta`, `accionesDisponibles`) se ignoran, así que un registro se puede reenviar tal como llegó.

```bash
curl -X PATCH http://localhost:8080/api/v1/proyectos-de-grado/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/merge-patch+json' \
  -d '{"viabilidad": 8, "soluciones": null}'
```

Se acepta `application/merge-patch+json` (el tipo del estándar, el que usa el frontend) y `application/json`. `PUT` ya no existe y responde 405.

### Errores

Los errores siguen el estándar [RFC 9457 (Problem Details)](https://www.rfc-editor.org/rfc/rfc9457), con el tipo de contenido `application/problem+json`:

```json
{
  "title": "Not Found",
  "status": 404,
  "detail": "No existe ningún registro con id 999."
}
```

Si un campo no cumple las validaciones (obligatorio, largo máximo, rango), la respuesta detalla cada uno en `errores`:

```json
{
  "status": 400,
  "detail": "Hay datos inválidos.",
  "errores": { "titulo": "es obligatorio", "viabilidad": "debe estar entre 1 y 10" }
}
```

| Código | Cuándo |
|---|---|
| 400 | Datos inválidos: JSON mal formado, campo inexistente, relación con un id que no existe o un campo que no cumple las validaciones |
| 401 | No hay sesión, o el token venció o no es válido; la cabecera `WWW-Authenticate: Bearer` lo indica |
| 403 | Hay sesión, pero la cuenta no es administradora (para crear, editar o borrar) |
| 404 | El registro o la ruta no existen |
| 405 | Método HTTP no permitido en esa ruta (por ejemplo, `PUT`); la cabecera `Allow` indica los permitidos |
| 415 | Tipo de contenido no soportado (por ejemplo, `text/plain` en un `POST` o un `PATCH`) |
| 409 | No se puede eliminar porque tiene registros asociados, o el estado de la ejecución no permite la acción |
| 500 | Error inesperado (el detalle queda en el log del servidor) |
| 503 | No se pudo verificar el token, por ejemplo porque no se pudieron obtener las claves de Google |

### Recursos disponibles

| Recurso | Ruta base |
|---|---|
| Universidades | `/api/v1/universidades` |
| Estudiantes | `/api/v1/estudiantes` |
| Personal Docente | `/api/v1/personal-docente` |
| Proyectos de Grado | `/api/v1/proyectos-de-grado` |
| Ejecuciones | `/api/v1/ejecuciones` |
| Soluciones | `/api/v1/soluciones` |
| Resultados | `/api/v1/resultados` |
| Regiones | `/api/v1/regiones` |
| Problemas | `/api/v1/problemas` |
| Necesidades | `/api/v1/necesidades` |
| Recolección de Información | `/api/v1/recolecciones` |
| Recopilación | `/api/v1/recopilaciones` |
| Interfaz de Ingreso | `/api/v1/interfaces-ingreso` |
| Carreras (catálogo) | `/api/v1/carreras` |
| Conocimientos (catálogo) | `/api/v1/conocimientos` |

Las carreras de una universidad y los conocimientos de un docente se eligen de su catálogo, como cualquier relación de muchos a muchos: `"carreras": [{"id": 1}, {"id": 4}]`. En un catálogo el nombre no se repite, sin distinguir mayúsculas: cargar "medicina" cuando ya existe "Medicina" responde 400 con `"errores": {"nombre": "ya existe"}`.

La `ejecucion` de un estudiante es la de su proyecto: la API la devuelve, pero no se edita (si llega en un pedido, se ignora).

### Estado de una ejecución

Toda ejecución empieza **Pendiente**, y su estado solo cambia con estas acciones (`POST`, sin cuerpo). Cada una responde la ejecución actualizada, o 409 si el estado actual no la permite. El campo `accionesDisponibles` de cada ejecución indica cuáles se pueden aplicar. Enviar en un alta o una edición un `estado` distinto del actual responde 400.

| Acción | Ruta | Cambio de estado |
|---|---|---|
| Comenzar | `/api/v1/ejecuciones/{id}/comenzar` | Pendiente → En curso |
| Pausar | `/api/v1/ejecuciones/{id}/pausar` | En curso → Pausado |
| Reanudar | `/api/v1/ejecuciones/{id}/reanudar` | Pausado → En curso |
| Finalizar | `/api/v1/ejecuciones/{id}/finalizar` | En curso → Finalizado |
| Cancelar | `/api/v1/ejecuciones/{id}/cancelar` | Pendiente, En curso o Pausado → Cancelado |

---

## Arquitectura

El proyecto sigue una arquitectura en capas con clases base genéricas que eliminan la repetición de código:

```
Controller (REST)            recibe JSON, devuelve DTOs de respuesta
     ↓
Service (lógica de negocio)  valida DTOs de entrada; convierte con el mapper dentro de la transacción
     ↓
Repository (Spring Data JPA) trabaja con entidades
     ↓
Base de datos PostgreSQL
```

Cada capa tiene una clase/interfaz base genérica:

- **`BaseController`** / **`BaseControllerImpl`** — define y provee los 6 endpoints REST
- **`BaseService`** / **`BaseServiceImpl`** — define y provee las 6 operaciones CRUD con `@Transactional`
- **`MapeadorDeRecurso`** — las conversiones entidad ↔ DTO; MapStruct genera cada mapper al compilar
- **`BaseRepository`** — extiende `JpaRepository` con soporte de paginación

Los 15 recursos solo necesitan extender estas bases, sin reimplementar lógica repetida.

---

## Decisiones técnicas importantes

### DTOs: la API no expone las entidades
Cada recurso tiene dos records en `dto/`: uno de **entrada** (lo que acepta un `POST` o un `PATCH`, con sus reglas de validación) y uno de **respuesta** (lo que devuelve la API). Las entidades solo describen cómo se guardan los datos; `ModeloTest` verifica que no tengan anotaciones de Jackson ni de validación. Así:
- Solo se puede editar lo que está en el record de entrada: un campo nuevo de una entidad no queda editable ni visible por accidente.
- La base puede cambiar sin cambiar el JSON, y al revés.
- La respuesta se arma dentro de la transacción, con las consultas que necesita y sin cargar datos con la sesión cerrada.

Las relaciones salen como `{"id": 1, "etiqueta": "UNCuyo"}` (`Ref`) y entran como `{"id": n}` (`IdRef`). Los mappers los genera MapStruct al compilar: si un campo de un DTO queda sin completar, el build falla. Un alta y una edición siguen el mismo camino: el JSON recibido se combina con el estado del registro (vacío en un alta) con `MergePatch` (RFC 7396), se lee como record de entrada, se valida y se copia a la entidad.

### Eliminación segura (@BloqueaEliminacion y @Composicion)
No se puede eliminar un registro que tiene otros asociados (por ejemplo, una universidad con estudiantes): la API responde con un mensaje que indica cuántos hay, para reasignarlos o eliminarlos primero. Las composiciones del [diagrama de clases](#diagrama-de-clases) (proyecto → ejecución → resultados) sí se eliminan junto con su todo.

### Flyway en lugar de ddl-auto
El esquema se define en scripts SQL versionados (`db/migration`) que Flyway aplica en orden. Hibernate solo valida (`ddl-auto=validate`) que las entidades coincidan con las tablas. Los datos de ejemplo están en una carpeta aparte (`db/datos-ejemplo`) para poder excluirlos. Se cargan con IDs fijos y después las secuencias se reinician en 10 para no chocar con los registros nuevos.

### Consultas: sin N+1 e índices en las claves foráneas
Un listado no hace más consultas porque tenga más filas:
- **Carga por lotes** (`hibernate.default_batch_fetch_size=50`): las relaciones de todas las filas se piden juntas, con `WHERE id IN (...)`, en lugar de una consulta por fila.
- **`@EntityGraph`** en los repositorios con relaciones uno a uno inversas (proyecto → ejecución, recolección → recopilación e interfaz, solución → proyecto): Hibernate no puede cargarlas de forma diferida, así que se traen en la misma consulta del listado.
- **Índices** en todas las claves foráneas (migración V7). PostgreSQL no los crea solo; sin ellos, buscar los hijos de un registro o borrarlo recorre la tabla hija entera.

Medido con los datos de ejemplo, cargar las 15 pantallas pasó de 91 consultas a 34. `ConsultasTest` lo verifica en cada build. La tabla del frontend pide los registros de a 20 (`/page`).

### Modelo normalizado y reglas en la base
El modelo está en cuarta forma normal (migración V6): ninguna columna guarda listas (las carreras y los conocimientos son catálogos), ningún dato se repite (la ejecución de un estudiante se obtiene de su proyecto) y cada relación de muchos a muchos tiene su propia tabla. Las reglas que la aplicación valida (campos obligatorios, rangos, nombres únicos) también están en la base como `NOT NULL`, `CHECK` e índices únicos, así que un `INSERT` directo tampoco puede saltearlas. Si la migración encuentra datos que no puede convertir sin perder información, se detiene y explica qué corregir. El análisis forma normal por forma normal está en [Modelo lógico y normalización](docs/modelo-logico.md).

### Inicio de sesión con Google, sin credenciales en el servidor
El frontend inicia sesión con Firebase Authentication y envía el ID token de Firebase en cada pedido. El backend lo valida por su cuenta, sin llamar a Firebase en cada pedido: comprueba la firma con las claves públicas de Google (que descarga una vez y guarda en memoria), el emisor, la audiencia (el id del proyecto) y el vencimiento, y además exige un correo verificado y una sesión iniciada con Google. Para eso alcanza el *resource server* de Spring Security: no hace falta el SDK de administración de Firebase ni guardar una cuenta de servicio. No hay sesión de servidor ni cookies, así que tampoco aplica CSRF. Los permisos se deciden por correo (`APP_ADMINS`); ocultar los botones en el frontend es solo comodidad, porque el backend vuelve a comprobarlo en cada pedido.

---

## Modelo de datos

La base se diseñó en dos pasos, cada uno documentado en `docs/`:

- **[Modelo entidad-relación](docs/modelo-er/README.md):** 15 entidades y 20 relaciones en la notación de Elmasri y Navathe, divididas en cuatro vistas, con las decisiones de modelado y cómo cada relación se convierte en tablas.
- **[Modelo lógico y normalización](docs/modelo-logico.md):** las 23 tablas con sus claves, restricciones e índices, y por qué el esquema cumple hasta la cuarta forma normal.

![Vista 1 del modelo entidad-relación: de la solución a los resultados](docs/modelo-er/vista-1-trabajo-academico.svg)

---

## Diagrama de clases

Refleja el modelo tal como está en el código. Está escrito en [Mermaid](https://mermaid.js.org/): GitHub lo dibuja a partir del texto, así que se actualiza en el mismo commit que el código.

```mermaid
classDiagram
    direction LR

    class Universidad {
        String cunaDelConocimiento
        boolean esPublica
    }
    class Carrera {
        String nombre
    }
    class Conocimiento {
        String nombre
    }
    class Region {
        String aspectosSocioCulturales
        String nivelGrupal
        String nivelPersonal
        String parteEspecificaDelPais
    }
    class Problemas {
        String definir
    }
    class Necesidades {
        String definir
    }
    class RecoleccionDeInformacion {
        String datosDeLosAfectados
        String datosDeLosDirectamenteInteresados
    }
    class Recopilacion {
        String datosMayorFavorabilidad
        String datosMayorUrgencia
    }
    class InterfazIngresoInformacion {
        String comentariosAbiertosEnLinea
        String formularioEnLinea
        String plataformaDeSoftware
    }
    class PersonalDocente {
        String nombre
        String apellido
        String experiencia
        int trayectoria
    }
    class Estudiante {
        String nombre
        String apellido
        boolean aspiranteAGrado
        getEjecucion() EjecucionDelProyecto
    }
    class ProyectoDeGrado {
        String titulo
        String alcance
        String objetivo
        int costo
        String planDeProyecto
        int tiempoDeRealizacion
        int viabilidad
    }
    class Soluciones {
        String alternativas
    }
    class EjecucionDelProyecto {
        EstadoEjecucion estado
        int recursosDisponibles
        comenzarDesarrolloDelProyecto()
        pausarDesarrolloDelProyecto()
        reanudarDesarrolloDelProyecto()
        finalizarDesarrolloDelProyecto()
        cancelarDesarrolloDelProyecto()
        getAccionesDisponibles() List~AccionEjecucion~
    }
    class Resultados {
        String implementacionFinalizada
        int efectosPositivosYNegativos
        int medidasDeSatisfaccionDeDiferentesAspectos
    }
    class EstadoEjecucion {
        <<enumeration>>
        PENDIENTE
        EN_CURSO
        PAUSADO
        FINALIZADO
        CANCELADO
    }

    Universidad "*" -- "*" Region : interactúan
    Universidad "*" --> "*" Carrera : ofrece
    Universidad "*" -- "*" PersonalDocente : interactúan
    Universidad "0..1" -- "*" Estudiante : interactúan
    Universidad "0..1" --> "*" RecoleccionDeInformacion : hace

    Region "0..1" --> "*" Problemas : discute
    Region "0..1" --> "*" Necesidades : discute
    Problemas "*" o-- "*" InterfazIngresoInformacion : ingresa
    Necesidades "*" o-- "*" InterfazIngresoInformacion : ingresa

    RecoleccionDeInformacion "0..1" o-- "0..1" Recopilacion
    RecoleccionDeInformacion "0..1" o-- "0..1" InterfazIngresoInformacion

    PersonalDocente "*" --> "0..1" Recopilacion : participa
    PersonalDocente "*" --> "*" Conocimiento : domina
    PersonalDocente "0..1" -- "*" Estudiante
    PersonalDocente "*" -- "*" EjecucionDelProyecto : está pendiente

    Estudiante "*" --> "0..1" ProyectoDeGrado : hace
    Estudiante "*" -- "*" Soluciones : piensa

    ProyectoDeGrado "0..1" o-- "0..1" Soluciones : define una
    ProyectoDeGrado "1" *-- "0..1" EjecucionDelProyecto : depende
    EjecucionDelProyecto "1" *-- "0..1" Resultados : depende
    EjecucionDelProyecto --> EstadoEjecucion
```

**Cómo leerlo**

| Símbolo | Significado |
|---|---|
| `*--` (rombo lleno) | Composición: al eliminar el todo se eliminan sus partes (proyecto → ejecución → resultados) |
| `o--` (rombo vacío) | Agregación: las partes existen por separado; el todo no se puede eliminar mientras tenga partes |
| `-->` | Asociación que se recorre en un sentido |
| `--` | Asociación |
| `0..1` / `*` | Ninguno o uno / muchos |

Todas las entidades heredan `id` de la clase `Base`.

**Diferencias con el diagrama original de la materia**

- *Recopilación* e *interfaz de ingreso* son partes de una *recolección* (agregación), no subclases: cada recolección puede tener las dos.
- Un docente puede pertenecer a varias universidades, y una ejecución puede tener varios docentes. Los estudiantes de una ejecución son los de su proyecto.
- Las carreras y los conocimientos son catálogos (clases propias) en lugar de textos con listas, para cumplir la primera forma normal.
- Una ejecución siempre pertenece a un proyecto, y un resultado, a una ejecución (multiplicidad `1` del lado del todo).
- Cada estudiante pertenece a una universidad, y cada problema o necesidad, a una región.
- Se quitaron los métodos que no tienen comportamiento en una aplicación de carga de datos. Quedan las acciones de la ejecución, que cambian su estado: además de comenzar y finalizar, se agregaron pausar, reanudar y cancelar.
- En *Resultados*, los efectos y las medidas de satisfacción son datos, no métodos.
- *Universidad* tiene un solo booleano, `esPublica`, en lugar de `privada` y `pública`; `aspiranteAGrado` es booleano, y el estado de la ejecución es un enum.

<details>
<summary>Diagrama original</summary>

<img width="1085" height="702" alt="Diagrama de clases original de la materia" src="https://github.com/user-attachments/assets/79c093df-da47-48f6-9b62-407431a1a292" />

</details>


## Autor

**Matías López**  
ITU Mendoza — Programación Orientada a Objetos  
2026
