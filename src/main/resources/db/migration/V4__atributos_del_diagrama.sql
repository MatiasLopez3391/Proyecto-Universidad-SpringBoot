-- Atributos alineados con el diagrama de clases.

-- Universidad: "privada" y "publica" (dos textos "Sí"/"No") pasan a un solo
-- booleano. Si los dos textos se contradicen, decide "publica".
ALTER TABLE universidad ADD COLUMN es_publica BOOLEAN;
UPDATE universidad
SET es_publica = CASE
    WHEN publica = 'Sí' THEN TRUE
    WHEN publica = 'No' THEN FALSE
    WHEN privada = 'Sí' THEN FALSE
    WHEN privada = 'No' THEN TRUE
    ELSE FALSE
END;
ALTER TABLE universidad
    ALTER COLUMN es_publica SET NOT NULL,
    ALTER COLUMN es_publica SET DEFAULT FALSE,
    DROP COLUMN privada,
    DROP COLUMN publica;

-- Estudiante: "aspiranteagrado" guardaba 0 o 1; pasa a booleano.
ALTER TABLE estudiante
    ALTER COLUMN aspiranteagrado TYPE BOOLEAN USING aspiranteagrado <> 0,
    ALTER COLUMN aspiranteagrado SET DEFAULT FALSE;

-- Ejecución: la columna del estado deja de llamarse "proyecto_de_grado_terminado",
-- que sugería un sí/no, y pasa a "estado".
ALTER TABLE ejecucion_del_proyecto RENAME COLUMN proyecto_de_grado_terminado TO estado;
ALTER TABLE ejecucion_del_proyecto RENAME CONSTRAINT chk_ejecucion_estado TO chk_ejecucion_del_proyecto_estado;
