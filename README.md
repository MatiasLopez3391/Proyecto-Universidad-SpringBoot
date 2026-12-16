# Sistema Universidad — Spring Boot + React

[![CI](https://github.com/MatiasLopez3391/Proyecto-Universidad-SpringBoot/actions/workflows/ci.yml/badge.svg)](https://github.com/MatiasLopez3391/Proyecto-Universidad-SpringBoot/actions/workflows/ci.yml)

Sistema de gestión académica universitaria desarrollado como proyecto integrador para la materia **Programación Orientada a Objetos** en el ITU Mendoza.

---

## Tecnologías utilizadas

| Capa | Tecnología |
|---|---|
| Backend | Java 21 · Spring Boot 4.2 · Hibernate 7 · Spring Data JPA · Jackson 3 |
| Base de datos | PostgreSQL 16 (Docker) · Flyway |
| Build | Gradle 9.3 |
| Frontend | React 19 · Vite 8 · Axios |
| Estilos | CSS Variables · Google Fonts (Cormorant Garamond + Jost) |
| IDE | IntelliJ IDEA 2026.1.1 |

---

## Estructura del proyecto

```
universidad-springboot/
├── src/main/java/com/example/demo/
│   ├── UniversidadApplication.java     # Punto de entrada Spring Boot
│   ├── JacksonConfig.java              # Configuración JSON (relaciones como {id, etiqueta})
│   ├── config/ReferenciasModule.java   # Relaciones en JSON como {id, etiqueta}
│   ├── exception/                      # Excepciones propias (EntidadEnUsoException)
│   ├── model/                          # 13 entidades JPA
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
│   │   └── InterfazIngresoInformacion.java
│   ├── repository/                     # 13 interfaces JPA (CRUD automático)
│   ├── service/                        # Interfaces + implementaciones de servicio
│   └── controller/                     # Controladores REST
├── src/main/resources/
│   ├── application.properties          # Conexión a PostgreSQL, Flyway, JPA, servidor
│   └── db/
│       ├── migration/                  # Esquema versionado (V1__esquema_inicial.sql)
│       └── datos-ejemplo/              # Datos de prueba (V2__datos_de_ejemplo.sql)
├── docker-compose.yml                  # PostgreSQL para desarrollo local
└── frontend/                           # Aplicación React (Vite)
    ├── index.html
    └── src/
        ├── main.jsx
        ├── App.jsx                     # Shell principal + estilos globales
        ├── components/
        │   ├── Landing.jsx             # Pantalla inicial con frases filosóficas
        │   └── GenericCRUD.jsx         # Componente CRUD reutilizable
        └── services/
            └── api.js                  # Servicios Axios por entidad
```

---

## Cómo ejecutar el proyecto

### Requisitos previos

- JDK 21
- Node.js 22 (o 20.19+)
- Docker (con Docker Compose)
- IntelliJ IDEA (recomendado)

### Base de datos

```bash
# Desde la raíz del proyecto
docker compose up -d
```

Levanta PostgreSQL 16 en `localhost:5432` (base, usuario y contraseña: `universidad`). Los datos se guardan en un volumen de Docker y se conservan al reiniciar. Para empezar desde cero: `docker compose down -v`.

### Backend

```bash
./gradlew bootRun
```

Al arrancar, Flyway crea las tablas y carga los datos de ejemplo. El servidor queda disponible en `http://localhost:8080`.

Para usar otra base de datos, definir las variables `DB_URL`, `DB_USUARIO` y `DB_CLAVE`. Para no cargar los datos de ejemplo: `FLYWAY_LOCATIONS=classpath:db/migration`.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

La aplicación React queda disponible en `http://localhost:3000`.

### Tests

```bash
./gradlew test
```

No hace falta Docker ni tener la base levantada: las pruebas de integración usan un PostgreSQL 16 embebido, con las mismas migraciones de Flyway y los datos de ejemplo. La base vuelve a su estado inicial después de cada prueba.

| Tipo | Clases | Qué verifica |
|---|---|---|
| Capa web | `ManejadorDeErroresTest` | Códigos HTTP y formato RFC 9457 de cada error, con el servicio simulado |
| Integración | `EdicionTest`, `EliminacionTest`, `ValidacionTest`, `SerializacionTest` | La aplicación completa contra PostgreSQL: relaciones, borrado seguro, composiciones, validaciones y formato de las respuestas |

GitHub Actions ejecuta los tests y compila el frontend en cada `push` (ver `.github/workflows/ci.yml`).

---

## API REST — Endpoints disponibles

Todos los recursos siguen el mismo patrón bajo `/api/v1/`:

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/v1/{recurso}` | Listar todos |
| GET | `/api/v1/{recurso}/page` | Listar paginado |
| GET | `/api/v1/{recurso}/{id}` | Obtener por ID |
| POST | `/api/v1/{recurso}` | Crear nuevo (el `id` del cuerpo se ignora) |
| PUT | `/api/v1/{recurso}/{id}` | Modificar los campos enviados |
| DELETE | `/api/v1/{recurso}/{id}` | Eliminar |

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
| 400 | Datos inválidos: JSON mal formado, campo inexistente o de solo lectura, relación con un id que no existe o un campo que no cumple las validaciones |
| 404 | El registro o la ruta no existen |
| 405 | Método HTTP no permitido en esa ruta |
| 409 | No se puede eliminar porque tiene registros asociados, o el estado de la ejecución no permite la acción |
| 500 | Error inesperado (el detalle queda en el log del servidor) |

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

### Estado de una ejecución

Toda ejecución empieza **Pendiente**, y su estado solo cambia con estas acciones (`POST`, sin cuerpo). Cada una responde la ejecución actualizada, o 409 si el estado actual no la permite. El campo `accionesDisponibles` de cada ejecución indica cuáles se pueden aplicar.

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
Controller (REST)
     ↓
Service (lógica de negocio)
     ↓
Repository (acceso a datos — Spring Data JPA)
     ↓
Base de datos PostgreSQL
```

Cada capa tiene una clase/interfaz base genérica:

- **`BaseController`** / **`BaseControllerImpl`** — define y provee los 6 endpoints REST
- **`BaseService`** / **`BaseServiceImpl`** — define y provee las 6 operaciones CRUD con `@Transactional`
- **`BaseRepository`** — extiende `JpaRepository` con soporte de paginación

Las 13 entidades concretas solo necesitan extender estas bases, sin reimplementar lógica repetida.

---

## Decisiones técnicas importantes

### Relaciones en JSON como referencias (ReferenciasModule)
Cada relación se devuelve como `{"id": 1, "etiqueta": "UNCuyo"}` en lugar de la entidad completa. Así el frontend muestra con quién está relacionado cada registro y se evitan las respuestas infinitas entre entidades que se referencian entre sí. Al guardar, el frontend envía cada relación como `{"id": n}` y el servicio la busca en la base.

### Eliminación segura (@BloqueaEliminacion y @Composicion)
No se puede eliminar un registro que tiene otros asociados (por ejemplo, una universidad con estudiantes): la API responde con un mensaje que indica cuántos hay, para reasignarlos o eliminarlos primero. Las composiciones del diagrama UML (proyecto → ejecución → resultados) sí se eliminan junto con su todo.

### Flyway en lugar de ddl-auto
El esquema se define en scripts SQL versionados (`db/migration`) que Flyway aplica en orden. Hibernate solo valida (`ddl-auto=validate`) que las entidades coincidan con las tablas. Los datos de ejemplo están en una carpeta aparte (`db/datos-ejemplo`) para poder excluirlos. Se cargan con IDs fijos y después las secuencias se reinician en 10 para no chocar con los registros nuevos.

---

## Diagrama UML
<img width="1085" height="702" alt="universidad" src="https://github.com/user-attachments/assets/79c093df-da47-48f6-9b62-407431a1a292" />


## Autor

**Matías López**  
ITU Mendoza — Programación Orientada a Objetos  
2026
