-- Relaciones alineadas con el diagrama de clases.
-- Las que se pueden deducir de las relaciones actuales se convierten con sus datos;
-- las nuevas empiezan vacías.

-- 1. Problemas y necesidades se relacionan con la interfaz de ingreso ("ingresa"),
--    muchos a muchos. Cada necesidad pasa a la interfaz de su recolección, y cada
--    problema, a las interfaces de sus necesidades.
CREATE TABLE problema_interfaz (
    problema_id  BIGINT NOT NULL,
    interfaz_id  BIGINT NOT NULL,
    PRIMARY KEY (problema_id, interfaz_id),
    CONSTRAINT fk_problema_interfaz_problema FOREIGN KEY (problema_id) REFERENCES problemas (id),
    CONSTRAINT fk_problema_interfaz_interfaz FOREIGN KEY (interfaz_id) REFERENCES interfaz_ingreso_informacion (id)
);

CREATE TABLE necesidad_interfaz (
    necesidad_id  BIGINT NOT NULL,
    interfaz_id   BIGINT NOT NULL,
    PRIMARY KEY (necesidad_id, interfaz_id),
    CONSTRAINT fk_necesidad_interfaz_necesidad FOREIGN KEY (necesidad_id) REFERENCES necesidades (id),
    CONSTRAINT fk_necesidad_interfaz_interfaz  FOREIGN KEY (interfaz_id)  REFERENCES interfaz_ingreso_informacion (id)
);

INSERT INTO necesidad_interfaz (necesidad_id, interfaz_id)
SELECT n.id, i.id
FROM necesidades n
JOIN interfaz_ingreso_informacion i ON i.recoleccion_id = n.recoleccion_id;

INSERT INTO problema_interfaz (problema_id, interfaz_id)
SELECT DISTINCT n.problema_id, i.id
FROM necesidades n
JOIN interfaz_ingreso_informacion i ON i.recoleccion_id = n.recoleccion_id
WHERE n.problema_id IS NOT NULL;

-- 2. Se quitan las relaciones que el diagrama no tiene: necesidad → problema,
--    necesidad → recolección (reemplazada por la interfaz) y resultado → solución.
ALTER TABLE necesidades
    DROP COLUMN problema_id,
    DROP COLUMN recoleccion_id;
ALTER TABLE resultados DROP COLUMN soluciones_id;

-- 3. Un docente puede pertenecer a varias universidades ("interactúan", muchos a
--    muchos). Cada docente conserva la universidad que tenía.
CREATE TABLE docente_universidad (
    docente_id      BIGINT NOT NULL,
    universidad_id  BIGINT NOT NULL,
    PRIMARY KEY (docente_id, universidad_id),
    CONSTRAINT fk_docente_universidad_docente     FOREIGN KEY (docente_id)     REFERENCES personal_docente (id),
    CONSTRAINT fk_docente_universidad_universidad FOREIGN KEY (universidad_id) REFERENCES universidad (id)
);

INSERT INTO docente_universidad (docente_id, universidad_id)
SELECT id, universidad_id FROM personal_docente WHERE universidad_id IS NOT NULL;

ALTER TABLE personal_docente DROP COLUMN universidad_id;

-- 4. Relaciones nuevas del diagrama.
-- Universidad – región ("interactúan"), muchos a muchos.
CREATE TABLE universidad_region (
    universidad_id  BIGINT NOT NULL,
    region_id       BIGINT NOT NULL,
    PRIMARY KEY (universidad_id, region_id),
    CONSTRAINT fk_universidad_region_universidad FOREIGN KEY (universidad_id) REFERENCES universidad (id),
    CONSTRAINT fk_universidad_region_region      FOREIGN KEY (region_id)      REFERENCES region (id)
);

-- Estudiante – soluciones ("piensa"), muchos a muchos.
CREATE TABLE estudiante_solucion (
    estudiante_id  BIGINT NOT NULL,
    solucion_id    BIGINT NOT NULL,
    PRIMARY KEY (estudiante_id, solucion_id),
    CONSTRAINT fk_estudiante_solucion_estudiante FOREIGN KEY (estudiante_id) REFERENCES estudiante (id),
    CONSTRAINT fk_estudiante_solucion_solucion   FOREIGN KEY (solucion_id)   REFERENCES soluciones (id)
);

-- Docente – recopilación ("participa"): cada docente, como mucho en una.
ALTER TABLE personal_docente
    ADD COLUMN recopilacion_id BIGINT,
    ADD CONSTRAINT fk_docente_recopilacion FOREIGN KEY (recopilacion_id) REFERENCES recopilacion (id);

-- Universidad – recolección ("hace"): cada recolección la hace una universidad.
ALTER TABLE recoleccion_de_informacion
    ADD COLUMN universidad_id BIGINT,
    ADD CONSTRAINT fk_recoleccion_universidad FOREIGN KEY (universidad_id) REFERENCES universidad (id);
