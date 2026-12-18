package com.example.demo.integracion;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Cantidad de consultas SQL por listado: no debe crecer con la cantidad de filas
 * (problema N+1). Cuenta las sentencias que Hibernate prepara durante cada pedido.
 */
@TestPropertySource(properties = {
        "spring.jpa.properties.hibernate.generate_statistics=true",
        "logging.level.org.hibernate.engine.internal.StatisticalLoggingSessionEventListener=WARN"
})
class ConsultasTest extends PruebaDeIntegracion {

    private static final int FILAS_EXTRA = 30;

    @Autowired
    private EntityManagerFactory emf;

    @Autowired
    private JdbcTemplate jdbc;

    private Statistics estadisticas;

    @BeforeEach
    void prepararEstadisticas() {
        estadisticas = emf.unwrap(SessionFactory.class).getStatistics();
    }

    /** Hace el GET y devuelve cuántas consultas SQL ejecutó. */
    private long consultasDe(String ruta) throws Exception {
        estadisticas.clear();
        obtener(ruta).andExpect(status().isOk());
        return estadisticas.getPrepareStatementCount();
    }

    @ParameterizedTest(name = "GET {0}")
    @ValueSource(strings = {"/universidades", "/estudiantes", "/personal-docente", "/proyectos-de-grado",
            "/ejecuciones", "/soluciones", "/resultados", "/regiones", "/problemas", "/necesidades",
            "/recolecciones", "/recopilaciones", "/interfaces-ingreso", "/carreras", "/conocimientos"})
    @DisplayName("Listar todas las filas no cuesta más consultas que listar una sola")
    void listarTodoCuestaLoMismoQueUnaFila(String ruta) throws Exception {
        // Con el problema N+1, el listado completo haría una consulta más por fila y relación.
        // La página de una fila suma la consulta que cuenta el total.
        long unaFila = consultasDe(ruta + "/page?size=1");
        long todas = consultasDe(ruta);
        assertThat(todas).as("consultas de %s (una fila: %d)", ruta, unaFila).isLessThanOrEqualTo(unaFila);
    }

    @Test
    @DisplayName("Con 30 estudiantes más, cada uno con sus propias relaciones, el listado hace las mismas consultas")
    void estudiantesConVolumen() throws Exception {
        long antes = consultasDe("/estudiantes");

        // Cada estudiante nuevo tiene su propia universidad, su docente, su proyecto (con
        // ejecución y resultados) y una solución: nada se repite entre filas.
        for (int i = 1; i <= FILAS_EXTRA; i++) {
            Long universidad = insertar("INSERT INTO universidad (cuna_del_conocimiento, es_publica) VALUES (?, true)",
                    "Universidad " + i);
            Long docente = insertar("INSERT INTO personal_docente (nombre, apellido, trayectoria) VALUES (?, 'X', 1)",
                    "Docente " + i);
            Long solucion = insertar("INSERT INTO soluciones (alternativas) VALUES (?)", "Solución " + i);
            Long proyecto = insertar("INSERT INTO proyecto_de_grado (titulo, costo, tiempo_de_realizacion, viabilidad, "
                    + "soluciones_id) VALUES (?, 1, 1, 5, " + solucion + ")", "Proyecto " + i);
            Long ejecucion = insertar("INSERT INTO ejecucion_del_proyecto (estado, recursos_disponibles, "
                    + "proyecto_de_grado_id) VALUES ('PENDIENTE', 0, ?)", proyecto);
            insertar("INSERT INTO resultados (implementacion_finalizada, efectos_positivosynegativos, "
                    + "medidas_de_satisfaccion_de_diferentes_aspectos, ejecucion_id) VALUES ('X', 5, 5, ?)", ejecucion);
            Long estudiante = insertar("INSERT INTO estudiante (nombre, apellido, aspiranteagrado, universidad_id, "
                    + "docente_id, proyecto_id) VALUES (?, 'X', false, " + universidad + ", " + docente + ", "
                    + proyecto + ")", "Estudiante " + i);
            jdbc.update("INSERT INTO estudiante_solucion (estudiante_id, solucion_id) VALUES (?, ?)", estudiante, solucion);
        }

        assertThat(leer("/estudiantes").size()).isEqualTo(6 + FILAS_EXTRA);
        assertThat(consultasDe("/estudiantes")).as("consultas con %d filas más", FILAS_EXTRA).isEqualTo(antes);
        assertThat(consultasDe("/proyectos-de-grado")).isLessThanOrEqualTo(consultasDe("/proyectos-de-grado/page?size=1"));
        assertThat(consultasDe("/soluciones")).isLessThanOrEqualTo(consultasDe("/soluciones/page?size=1"));
    }

    @Test
    @DisplayName("Todas las claves foráneas tienen un índice que empieza por su columna")
    void clavesForaneasIndexadas() {
        var sinIndice = jdbc.queryForList("""
                SELECT c.conrelid::regclass || '.' || a.attname
                FROM pg_constraint c
                JOIN pg_attribute a ON a.attrelid = c.conrelid AND a.attnum = c.conkey[1]
                WHERE c.contype = 'f'
                  AND NOT EXISTS (SELECT 1 FROM pg_index i
                                  WHERE i.indrelid = c.conrelid AND i.indkey[0] = c.conkey[1])
                """, String.class);
        assertThat(sinIndice).isEmpty();
    }

    /** Ejecuta un INSERT ... RETURNING id con un parámetro y devuelve el id nuevo. */
    private Long insertar(String sql, Object parametro) {
        return jdbc.queryForObject(sql + " RETURNING id", Long.class, parametro);
    }
}
