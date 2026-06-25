# Sistema Universidad — Spring Boot + React

Sistema de gestión académica universitaria desarrollado como proyecto integrador para la materia **Programación Orientada a Objetos** en el ITU Mendoza.

---

## Tecnologías utilizadas

| Capa | Tecnología |
|---|---|
| Backend | Java 23 · Spring Boot 3.2.5 · Hibernate 6 · Spring Data JPA |
| Base de datos | H2 (in-memory) |
| Build | Gradle 9.3 |
| Frontend | React 18 · Vite · Axios |
| Estilos | CSS Variables · Google Fonts (Cormorant Garamond + Jost) |
| IDE | IntelliJ IDEA 2026.1.1 |

---

## Estructura del proyecto

```
universidad-springboot/
├── src/main/java/com/example/demo/
│   ├── UniversidadApplication.java     # Punto de entrada Spring Boot
│   ├── JacksonConfig.java              # Configuración JSON (Hibernate6Module)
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
│   ├── application.properties          # Configuración H2, JPA, servidor
│   └── data.sql                        # Datos iniciales + reinicio de secuencias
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

- JDK 23
- Node.js 18+
- IntelliJ IDEA (recomendado)

### Backend

```bash
# Desde la raíz del proyecto
./gradlew bootRun
```

El servidor queda disponible en `http://localhost:8080`.  
La consola H2 está en `http://localhost:8080/h2-console` con los datos:
- **JDBC URL:** `jdbc:h2:mem:universidaddb`
- **Usuario:** `sa`
- **Contraseña:** *(vacía)*

### Frontend

```bash
cd frontend
npm install
npm run dev
```

La aplicación React queda disponible en `http://localhost:3000`.

---

## API REST — Endpoints disponibles

Todos los recursos siguen el mismo patrón bajo `/api/v1/`:

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/v1/{recurso}` | Listar todos |
| GET | `/api/v1/{recurso}/page` | Listar paginado |
| GET | `/api/v1/{recurso}/{id}` | Obtener por ID |
| POST | `/api/v1/{recurso}` | Crear nuevo |
| PUT | `/api/v1/{recurso}/{id}` | Actualizar |
| DELETE | `/api/v1/{recurso}/{id}` | Eliminar |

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
Base de datos H2 (in-memory)
```

Cada capa tiene una clase/interfaz base genérica:

- **`BaseController`** / **`BaseControllerImpl`** — define y provee los 6 endpoints REST
- **`BaseService`** / **`BaseServiceImpl`** — define y provee las 6 operaciones CRUD con `@Transactional`
- **`BaseRepository`** — extiende `JpaRepository` con soporte de paginación

Las 13 entidades concretas solo necesitan extender estas bases, sin reimplementar lógica repetida.

---

## Decisiones técnicas importantes

### Hibernate6Module (JacksonConfig)
Las relaciones `LAZY` de JPA generan proxies que Jackson no sabe serializar, lo que provoca `StackOverflowError` por recursión infinita en relaciones bidireccionales. Se resuelve registrando el `Hibernate6Module` globalmente en el `ObjectMapper`.

### data.sql + secuencias H2
Los datos iniciales se insertan con IDs fijos. Para evitar colisiones al crear nuevos registros, al final del `data.sql` se reinician todas las secuencias con `ALTER TABLE x ALTER COLUMN id RESTART WITH 10`.

### spring.jpa.defer-datasource-initialization=true
Garantiza que Hibernate cree las tablas **antes** de que Spring ejecute el `data.sql`, evitando errores de "tabla no encontrada".

---

## Diagrama UML
<img width="1085" height="702" alt="universidad" src="https://github.com/user-attachments/assets/79c093df-da47-48f6-9b62-407431a1a292" />


## Autor

**Matías López**  
ITU Mendoza — Programación Orientada a Objetos  
2026
